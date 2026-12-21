package com.autostop.remote.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.autostop.remote.*
import kotlinx.coroutines.*
import java.io.*
import java.net.*

class ClientService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var socket: Socket? = null
    private var writer: BufferedWriter? = null
    private var connected = false

    override fun onCreate() {
        super.onCreate()
        createChannel()
        startForeground(1, notif("AutoStop running"))
        startLoop()
    }

    private fun startLoop() = scope.launch {
        val prefs = getSharedPreferences("autostop", Context.MODE_PRIVATE)
        val pin = prefs.getString("pin", "") ?: ""
        while (kotlinx.coroutines.currentCoroutineContext().isActive) {
            if (!connected && pin.isNotEmpty()) {
                var foundIp: String? = null
                val job = Discovery.discover(scope, this@ClientService) { ip -> foundIp = ip }
                delay(5000)
                job.cancel()
                if (foundIp != null) connectAndListen(foundIp!!, pin)
            }
            delay(2000)
        }
    }

    private suspend fun connectAndListen(ip: String, pin: String) {
        try {
            val s = Socket(ip, Protocol.TCP_PORT)
            val w = s.getOutputStream().bufferedWriter()
            val r = s.getInputStream().bufferedReader()
            w.write("AUTH|$pin\n"); w.flush()
            val resp = r.readLine() ?: return
            if (resp != Protocol.AUTH_OK) { s.close(); return }
            socket = s; writer = w; connected = true
            updateNotif("Connected to Author ($ip)")
            val exec = CommandExecutor(this@ClientService)
            while (kotlinx.coroutines.currentCoroutineContext().isActive) {
                val line = r.readLine() ?: break
                if (line == Protocol.CMD_OFF) {
                    exec.executeOff()
                }
            }
        } catch (_: Exception) {
        } finally {
            connected = false
            try { writer?.close() } catch (_: Exception) {}
            try { socket?.close() } catch (_: Exception) {}
            writer = null; socket = null
            updateNotif("AutoStop running — waiting for Author")
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(
                NotificationChannel("autostop", "AutoStop",
                    NotificationManager.IMPORTANCE_LOW))
        }
    }

    private fun notif(text: String): Notification =
        NotificationCompat.Builder(this, "autostop")
            .setContentTitle("AutoStop")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setOngoing(true).build()

    private fun updateNotif(text: String) {
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(1, notif(text))
    }

    override fun onDestroy() {
        connected = false
        try { socket?.close() } catch (_: Exception) {}
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}

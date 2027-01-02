package com.autostop.remote.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.autostop.remote.*
import kotlinx.coroutines.*
import java.io.*
import java.net.*

class ClientService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var socket: Socket? = null
    private var writer: BufferedWriter? = null
    private var connected = false

    companion object {
        @Volatile var isRunning = false
        var statusListener: ((String, String) -> Unit)? = null
        var eventListener: ((String) -> Unit)? = null
    }

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        createChannel()
        startForegroundCompat("AutoStop running")
        notifyStatus("Searching for Author...", "")
        startLoop()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    private fun startForegroundCompat(text: String) {
        val n = notif(text)
        try {
            if (Build.VERSION.SDK_INT >= 34) {
                ServiceCompat.startForeground(this, 1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
            } else {
                startForeground(1, n)
            }
        } catch (_: Exception) {
            try { startForeground(1, n) } catch (_: Exception) {}
        }
    }

    private fun notifyStatus(status: String, conn: String) {
        Handler(Looper.getMainLooper()).post { statusListener?.invoke(status, conn) }
    }

    private fun notifyEvent(event: String) {
        Handler(Looper.getMainLooper()).post { eventListener?.invoke(event) }
    }

    private fun startLoop() = scope.launch {
        val prefs = getSharedPreferences("autostop", Context.MODE_PRIVATE)
        val pin = prefs.getString("pin", "") ?: ""
        if (pin.isEmpty()) { notifyStatus("No PIN configured", ""); return@launch }
        while (isActive && isRunning) {
            if (!connected) {
                val found = kotlinx.coroutines.CompletableDeferred<String?>()
                val job = Discovery.discover(scope, this@ClientService) { ip -> found.complete(ip) }
                val ip = kotlinx.coroutines.withTimeoutOrNull(5000) { found.await() }
                job.cancel()
                if (ip != null && isActive && isRunning) connectAndListen(ip, pin)
            }
            delay(2000)
        }
    }

    private suspend fun connectAndListen(ip: String, pin: String) {
        var s: Socket? = null
        try {
            s = Socket()
            s.connect(InetSocketAddress(ip, Protocol.TCP_PORT), 5000)
            try { s.soTimeout = 15000 } catch (_: Exception) {}
            val w = s.getOutputStream().bufferedWriter()
            val r = s.getInputStream().bufferedReader()
            w.write("AUTH|$pin\n"); w.flush()
            val resp = r.readLine() ?: return
            if (resp == Protocol.AUTH_BUSY) { notifyStatus("Author busy", ""); return }
            if (resp != Protocol.AUTH_OK) { notifyStatus("Auth failed", ""); return }

            socket = s; writer = w; connected = true
            try { s.soTimeout = 60000 } catch (_: Exception) {}
            updateNotif("Connected to Author ($ip)")
            notifyStatus("Connected", "Author: $ip")

            val exec = CommandExecutor(this@ClientService)
            while (kotlinx.coroutines.currentCoroutineContext().isActive && connected) {
                val line = try {
                    r.readLine()
                } catch (_: SocketTimeoutException) {
                    try { w.write("${Protocol.PING}\n"); w.flush() } catch (_: Exception) { break }
                    continue
                } catch (_: Exception) { null } ?: break
                when {
                    line == Protocol.CMD_OFF -> {
                        val result = exec.executeOff()
                        try {
                            w.write("${Protocol.CMD_OFF_RESULT}|1|${result.replace("\n", " ")}\n")
                            w.flush()
                        } catch (_: Exception) {}
                        notifyEvent("OFF executed: $result")
                    }
                    line == Protocol.PING -> {
                        try { w.write("${Protocol.PONG}\n"); w.flush() } catch (_: Exception) {}
                    }
                    line == "LOCK" -> {
                        val res = exec.executeLockOnly()
                        try { w.write("RESULT|LOCK|${res.replace("\n", " ")}\n"); w.flush() } catch (_: Exception) {}
                        notifyEvent("LOCK: $res")
                    }
                    line == "EXIT" || line == "HOME" -> {
                        val res = exec.executeExitApp()
                        try { w.write("RESULT|HOME|${res.replace("\n", " ")}\n"); w.flush() } catch (_: Exception) {}
                        notifyEvent("HOME: $res")
                    }
                    line == "RECENTS" -> {
                        val res = exec.executeClearRecents()
                        try { w.write("RESULT|RECENTS|${res.replace("\n", " ")}\n"); w.flush() } catch (_: Exception) {}
                        notifyEvent("RECENTS: $res")
                    }
                    line == "STATUS" -> {
                        val res = exec.executeGetStatus()
                        try { w.write("RESULT|STATUS|${res.replace("\n", " ")}\n"); w.flush() } catch (_: Exception) {}
                        notifyEvent("STATUS: $res")
                    }
                    line == "HIDE_APP" -> {
                        val res = exec.executeHideApp()
                        try { w.write("RESULT|HIDE_APP|${res.replace("\n", " ")}\n"); w.flush() } catch (_: Exception) {}
                        notifyEvent("HIDE_APP: $res")
                    }
                    line == "SHOW_APP" -> {
                        val res = exec.executeShowApp()
                        try { w.write("RESULT|SHOW_APP|${res.replace("\n", " ")}\n"); w.flush() } catch (_: Exception) {}
                        notifyEvent("SHOW_APP: $res")
                    }
                    line == "PRANK_ON" -> {
                        com.autostop.remote.ui.PrankOverlayManager.show(applicationContext)
                        com.autostop.remote.ui.PrankActivity.launch(applicationContext)
                        try { w.write("RESULT|PRANK_ON|OK: prank on\n"); w.flush() } catch (_: Exception) {}
                        notifyEvent("PRANK_ON: OK")
                    }
                    line == "PRANK_OFF" -> {
                        com.autostop.remote.ui.PrankOverlayManager.hide()
                        com.autostop.remote.ui.PrankActivity.close(applicationContext)
                        try { w.write("RESULT|PRANK_OFF|OK: prank off\n"); w.flush() } catch (_: Exception) {}
                        notifyEvent("PRANK_OFF: OK")
                    }
                    line.startsWith("PRANK_MSG|") -> {
                        val msgText = line.removePrefix("PRANK_MSG|").trim()
                        com.autostop.remote.ui.PrankActivity.sendMessage(applicationContext, msgText)
                        try { w.write("RESULT|PRANK_MSG|OK\n"); w.flush() } catch (_: Exception) {}
                        notifyEvent("PRANK_MSG: $msgText")
                    }
                }
            }
        } catch (_: Exception) {
        } finally {
            connected = false
            try { writer?.close() } catch (_: Exception) {}
            try { socket?.close() } catch (_: Exception) {}
            try { s?.close() } catch (_: Exception) {}
            writer = null; socket = null
            if (isRunning) {
                updateNotif("AutoStop running — waiting for Author")
                notifyStatus("Searching for Author...", "Disconnected")
            }
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(
                NotificationChannel("autostop", "AutoStop", NotificationManager.IMPORTANCE_LOW))
        }
    }

    private fun notif(text: String): Notification =
        NotificationCompat.Builder(this, "autostop")
            .setContentTitle("AutoStop")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setOngoing(true).build()

    private fun updateNotif(text: String) {
        try {
            val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            nm.notify(1, notif(text))
        } catch (_: Exception) {}
    }

    override fun onDestroy() {
        isRunning = false
        connected = false
        try { socket?.close() } catch (_: Exception) {}
        scope.cancel()
        notifyStatus("Service stopped", "")
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}

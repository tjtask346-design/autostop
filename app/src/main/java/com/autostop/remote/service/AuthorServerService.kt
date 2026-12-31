package com.autostop.remote.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.autostop.remote.AuthorServer
import com.autostop.remote.Discovery
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlin.random.Random

class AuthorServerService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var server: AuthorServer? = null
    private var pin: String = ""
    @Volatile private var connected = false

    companion object {
        @Volatile var isRunning = false
        @Volatile var instance: AuthorServerService? = null
        var statusListener: ((String, String) -> Unit)? = null
        var offResultListener: ((String) -> Unit)? = null
        private const val CHANNEL_ID = "autostop_author"
        private const val NOTIF_ID = 3
    }

    fun isConnected(): Boolean = connected
    fun getPin(): String = pin
    suspend fun sendCommand(cmd: String): Pair<Boolean, String> {
        val srv = server ?: return Pair(false, "AuthorServer not initialized")
        return srv.sendCommand(cmd)
    }

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        instance = this
        createChannel()
        startForegroundCompat()

        val prefs = getSharedPreferences("autostop_author", Context.MODE_PRIVATE)
        pin = prefs.getString("pin", null) ?: Random.nextInt(1000, 10000).toString().also {
            prefs.edit().putString("pin", it).apply()
        }

        server = AuthorServer(scope, pin,
            onConnected = { ip ->
                connected = true
                notifyStatus("Connected", "Client: $ip")
                updateNotif("Connected to client")
            },
            onDisconnected = {
                connected = false
                notifyStatus("Waiting for Victim...", "")
                updateNotif("Waiting for client")
            },
            onOffResult = { details -> offResultListener?.invoke(details) }
        )
        server?.start()
        Discovery.announce(scope, applicationContext, Build.MODEL ?: "phone")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    private fun startForegroundCompat() {
        val n = buildNotif("Waiting for client")
        try {
            if (Build.VERSION.SDK_INT >= 34) {
                ServiceCompat.startForeground(this, NOTIF_ID, n,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
            } else {
                startForeground(NOTIF_ID, n)
            }
        } catch (_: Exception) {
            try { startForeground(NOTIF_ID, n) } catch (_: Exception) {}
        }
    }

    private fun notifyStatus(status: String, conn: String) {
        Handler(Looper.getMainLooper()).post {
            statusListener?.invoke(status, conn)
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "AutoStop Author", NotificationManager.IMPORTANCE_LOW))
        }
    }

    private fun buildNotif(text: String): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("AutoStop Author")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setOngoing(true).build()

    private fun updateNotif(text: String) {
        try {
            val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            nm.notify(NOTIF_ID, buildNotif(text))
        } catch (_: Exception) {}
    }

    suspend fun sendOff(): Pair<Boolean, String> {
        return server?.sendOff() ?: Pair(false, "Server not running")
    }

    suspend fun awaitOffResult(timeoutMs: Long): String? {
        return server?.awaitOffResult(timeoutMs)
    }

    override fun onDestroy() {
        isRunning = false
        if (instance === this) instance = null
        server?.stop()
        server = null
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}

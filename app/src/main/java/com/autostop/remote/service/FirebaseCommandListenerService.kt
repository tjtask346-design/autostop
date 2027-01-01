package com.autostop.remote.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.autostop.remote.CommandExecutor
import com.autostop.remote.data.CommandDoc
import com.autostop.remote.data.CommandRepository
import com.autostop.remote.data.CommandStatus
import com.autostop.remote.data.CommandTypes
import com.autostop.remote.data.DeviceRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class FirebaseCommandListenerService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var listenerReg: ListenerRegistration? = null
    private var heartbeatJob: Job? = null
    private val processedCommands = LinkedHashSet<String>()
    private val cmdRepo = CommandRepository()
    private val deviceRepo by lazy { DeviceRepository(this) }

    companion object {
        private const val TAG = "AutoStopFirebase"
        private const val CHANNEL_ID = "autostop_listener"
        private const val NOTIF_ID = 2
        @Volatile var isRunning = false
    }

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        createChannel()
        startForegroundCompat()
        startListening()
        startHeartbeat()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    private fun startForegroundCompat() {
        val n = buildNotif("Listening for remote commands")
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

    private fun startListening() {
        val uid = deviceRepo.uid
        if (uid.isEmpty()) { stopSelf(); return }

        // Recover any commands stuck in EXECUTING from a previous crash/restart
        scope.launch {
            try {
                val stuck = FirebaseFirestore.getInstance().collection("commands")
                    .whereEqualTo("targetUid", uid)
                    .whereEqualTo("status", CommandStatus.EXECUTING)
                    .get().await()
                for (doc in stuck.documents) {
                    val cmd = doc.toObject(CommandDoc::class.java) ?: continue
                    if (System.currentTimeMillis() > cmd.expiresAt) {
                        cmdRepo.updateStatus(cmd.commandId, CommandStatus.EXPIRED, "Stuck, expired")
                    } else {
                        cmdRepo.updateStatus(cmd.commandId, CommandStatus.PENDING, "Retry after restart")
                    }
                }
            } catch (_: Exception) {}
        }

        val query = FirebaseFirestore.getInstance().collection("commands")
            .whereEqualTo("targetUid", uid)
            .whereEqualTo("status", CommandStatus.PENDING)
            .limit(50)

        listenerReg = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e(TAG, "Listener error", error)
                scope.launch {
                    delay(5000)
                    if (isRunning) { listenerReg?.remove(); startListening() }
                }
                return@addSnapshotListener
            }
            if (snapshot == null) return@addSnapshotListener
            val pending = snapshot.documents
                .mapNotNull { it.toObject(CommandDoc::class.java) }
                .sortedBy { it.createdAt }
            for (cmd in pending) {
                if (cmd.commandId in processedCommands) continue
                processedCommands.add(cmd.commandId)
                if (processedCommands.size > 100) {
                    val it = processedCommands.iterator()
                    if (it.hasNext()) { it.next(); it.remove() }
                }
                scope.launch { handleCommand(cmd) }
            }
        }
    }

    private suspend fun handleCommand(cmd: CommandDoc) {
        if (System.currentTimeMillis() > cmd.expiresAt) {
            cmdRepo.updateStatus(cmd.commandId, CommandStatus.EXPIRED, "Expired")
            return
        }
        val pairingStatus = try {
            val snap = FirebaseFirestore.getInstance().collection("pairings")
                .document(cmd.pairingId).get().await()
            if (snap.exists()) snap.getString("status") else null
        } catch (_: Exception) { null }
        if (pairingStatus != "APPROVED") {
            cmdRepo.updateStatus(cmd.commandId, CommandStatus.REJECTED, "Pairing revoked")
            return
        }

        cmdRepo.updateStatus(cmd.commandId, CommandStatus.EXECUTING, null)

        val executor = CommandExecutor(applicationContext)
        val result = try {
            when (cmd.commandType) {
                CommandTypes.EXIT_CURRENT_APP -> executor.executeExitApp()
                CommandTypes.LOCK_SCREEN -> executor.executeLockOnly()
                CommandTypes.CLEAR_RECENTS -> executor.executeClearRecents()
                CommandTypes.GET_DEVICE_STATUS -> executor.executeGetStatus()
                CommandTypes.FULL_OFF -> executor.executeOff()
                CommandTypes.HIDE_APP -> executor.executeHideApp()
                CommandTypes.SHOW_APP -> executor.executeShowApp()
                CommandTypes.PRANK_ON -> { com.autostop.remote.ui.PrankActivity.launch(applicationContext); "OK: prank on" }
                CommandTypes.PRANK_OFF -> { com.autostop.remote.ui.PrankActivity.close(applicationContext); "OK: prank off" }
                CommandTypes.PRANK_MSG -> {
                    val msgText = try { cmd.javaClass.getMethod("getPayload").invoke(cmd)?.toString()?.trim().orEmpty() } catch (_: Exception) { "" }
                    com.autostop.remote.ui.PrankActivity.sendMessage(applicationContext, msgText)
                    "OK: prank msg"
                }
                else -> "FAIL: unknown command"
            }
        } catch (e: Exception) { "Exception: ${e.message}" }

        val success = result.startsWith("OK")
        cmdRepo.updateStatus(cmd.commandId,
            if (success) CommandStatus.SUCCESS else CommandStatus.FAILED, result)

        try { deviceRepo.heartbeat() } catch (_: Exception) {}
    }

    private fun startHeartbeat() {
        heartbeatJob?.cancel()
        heartbeatJob = scope.launch {
            while (true) {
                try { deviceRepo.heartbeat() } catch (_: Exception) {}
                delay(30_000)
            }
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "AutoStop Listener", NotificationManager.IMPORTANCE_LOW))
        }
    }

    private fun buildNotif(text: String): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("AutoStop")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setOngoing(true).build()

    override fun onDestroy() {
        isRunning = false
        listenerReg?.remove(); listenerReg = null
        heartbeatJob?.cancel(); scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}

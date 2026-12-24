package com.autostop.remote.service

import android.content.Context
import android.util.Log
import com.autostop.remote.data.DeviceRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AutoStopFCMService : FirebaseMessagingService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        getSharedPreferences("autostop", Context.MODE_PRIVATE)
            .edit().putString("fcm_token", token).apply()
        scope.launch {
            try {
                val repo = DeviceRepository(applicationContext)
                if (repo.uid.isNotEmpty()) {
                    FirebaseFirestore.getInstance()
                        .collection("users").document(repo.uid)
                        .collection("devices").document(repo.deviceId)
                        .update("fcmToken", token).await()
                }
            } catch (_: Exception) {}
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        Log.d("AutoStopFCM", "Data: ${message.data}")
    }
}

package com.autostop.remote

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.messaging.FirebaseMessaging
import java.util.UUID

class AutoStopApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        try {
            val settings = FirebaseFirestoreSettings.Builder()
                .setPersistenceEnabled(true)
                .build()
            FirebaseFirestore.getInstance().firestoreSettings = settings
        } catch (_: Exception) {}

        val prefs = getSharedPreferences("autostop", MODE_PRIVATE)
        if (prefs.getString("installation_id", null) == null) {
            prefs.edit().putString("installation_id", UUID.randomUUID().toString()).apply()
        }

        CrashHandler.install(this)
        CrashHandler.cleanupOldLogs(this)

        try {
            if (FirebaseAuth.getInstance().currentUser != null) {
                FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                    prefs.edit().putString("fcm_token", token).apply()
                }
            }
        } catch (_: Exception) {}
    }
}

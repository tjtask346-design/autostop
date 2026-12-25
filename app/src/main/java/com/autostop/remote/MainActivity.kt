package com.autostop.remote

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.autostop.remote.auth.FirebaseAuthManager
import com.autostop.remote.ui.DifNetModeActivity
import com.autostop.remote.ui.LoginActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class MainActivity : AppCompatActivity() {
    private val notifPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<MaterialCardView>(R.id.cardSameNet).setOnClickListener {
            startActivity(Intent(this, LocalModeActivity::class.java))
        }

        findViewById<MaterialCardView>(R.id.cardDifNet).setOnClickListener {
            val auth = FirebaseAuthManager(this)
            if (auth.isSignedIn) {
                startActivity(Intent(this, DifNetModeActivity::class.java))
            } else {
                startActivity(Intent(this, LoginActivity::class.java))
            }
        }

        findViewById<MaterialButton>(R.id.btnHideApp).setOnClickListener {
            hideFromLauncher()
        }

        // Clear stale "hidden" flag if app somehow got restored
        getSharedPreferences(ShowAppReceiver.PREFS, MODE_PRIVATE)
            .edit().putBoolean(ShowAppReceiver.KEY_HIDDEN, false).apply()
    }

    private fun hideFromLauncher() {
        // Ensure notification permission on Android 13+
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            Toast.makeText(this, "Grant notification permission, then tap Hide again", Toast.LENGTH_LONG).show()
            return
        }

        try {
            // Show the restore notification FIRST, so even if disabling fails we have recovery
            showHiddenNotification()

            val pm = packageManager
            val comp = ComponentName(this, MainActivity::class.java)
            pm.setComponentEnabledSetting(
                comp,
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP
            )
            getSharedPreferences(ShowAppReceiver.PREFS, MODE_PRIVATE)
                .edit().putBoolean(ShowAppReceiver.KEY_HIDDEN, true).apply()
            Toast.makeText(this, "App hidden. Tap notification to restore.", Toast.LENGTH_LONG).show()
            finishAffinity()
        } catch (e: Exception) {
            Toast.makeText(this, "Hide failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun showHiddenNotification() {
        try {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (Build.VERSION.SDK_INT >= 26) {
                nm.createNotificationChannel(
                    NotificationChannel(
                        ShowAppReceiver.CHANNEL_ID,
                        "AutoStop Hidden",
                        NotificationManager.IMPORTANCE_HIGH
                    )
                )
            }
            val intent = Intent(this, ShowAppReceiver::class.java).apply {
                action = ShowAppReceiver.ACTION_SHOW_APP
            }
            val pi = PendingIntent.getBroadcast(
                this, 0, intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            val notif = NotificationCompat.Builder(this, ShowAppReceiver.CHANNEL_ID)
                .setContentTitle("AutoStop is hidden")
                .setContentText("Tap here to restore app icon")
                .setSmallIcon(android.R.drawable.ic_menu_view)
                .setContentIntent(pi)
                .setOngoing(true)
                .setAutoCancel(false)
                .build()
            nm.notify(ShowAppReceiver.HIDDEN_NOTIF_ID, notif)
        } catch (_: Exception) {}
    }
}

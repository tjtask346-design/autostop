package com.autostop.remote

import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.autostop.remote.auth.FirebaseAuthManager
import com.autostop.remote.ui.DifNetModeActivity
import com.autostop.remote.ui.LoginActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class MainActivity : AppCompatActivity() {
    private lateinit var btnHideApp: MaterialButton
    private val aliasName: String get() = "${packageName}.LauncherAlias"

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

        btnHideApp = findViewById(R.id.btnHideApp)
        updateButtonState()
        btnHideApp.setOnClickListener { toggleLauncherVisibility() }
    }

    private fun isLauncherHidden(): Boolean {
        return try {
            val alias = ComponentName(this, aliasName)
            val state = packageManager.getComponentEnabledSetting(alias)
            Log.d("AutoStop", "LauncherAlias state = $state")
            state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED ||
                state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER ||
                state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_UNTIL_USED
        } catch (e: Exception) {
            Log.e("AutoStop", "state check failed", e)
            false
        }
    }

    private fun updateButtonState() {
        btnHideApp.text = if (isLauncherHidden()) "Show in launcher" else "Hide from launcher"
    }

    private fun toggleLauncherVisibility() {
        try {
            val alias = ComponentName(this, aliasName)
            if (isLauncherHidden()) {
                packageManager.setComponentEnabledSetting(
                    alias,
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP
                )
                Log.d("AutoStop", "LauncherAlias ENABLED")
                Toast.makeText(this, "Icon restored — check app drawer",
                    Toast.LENGTH_SHORT).show()
                updateButtonState()
            } else {
                packageManager.setComponentEnabledSetting(
                    alias,
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP
                )
                Log.d("AutoStop", "LauncherAlias DISABLED")
                updateButtonState()

                // Force launcher redraw: send user to home screen
                try {
                    val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                        addCategory(Intent.CATEGORY_HOME)
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    startActivity(homeIntent)
                } catch (_: Exception) {}

                Toast.makeText(
                    this,
                    "Hidden. If icon still shows, swipe drawer fully or restart launcher.\n" +
                        "Restore: Settings → App → AutoStop → Open",
                    Toast.LENGTH_LONG
                ).show()
            }
        } catch (e: Exception) {
            Log.e("AutoStop", "toggle failed", e)
            Toast.makeText(this, "Failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}

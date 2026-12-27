package com.autostop.remote

import android.content.pm.PackageManager

import android.content.ComponentName

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.autostop.remote.auth.FirebaseAuthManager
import com.autostop.remote.ui.DifNetModeActivity
import com.autostop.remote.ui.LoginActivity
import com.google.android.material.card.MaterialCardView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // First-run: enable LauncherAlias so the icon appears after first open.
        // Manifest declares enabled=false to prevent synthetic App Info icon.
        val prefs = getSharedPreferences("autostop", MODE_PRIVATE)
        if (!prefs.getBoolean("launcher_alias_enabled_once", false)) {
            try {
                val alias = ComponentName(this, "${packageName}.LauncherAlias")
                packageManager.setComponentEnabledSetting(
                    alias,
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    0
                )
                prefs.edit().putBoolean("launcher_alias_enabled_once", true).apply()
            } catch (_: Exception) {}
        }
        setContentView(R.layout.activity_main)

        findViewById<MaterialCardView>(R.id.cardSameNet).setOnClickListener {
            startActivity(Intent(this, LocalModeActivity::class.java))
        }
        findViewById<MaterialCardView>(R.id.cardDifNet).setOnClickListener {
            val auth = FirebaseAuthManager(this)
            if (auth.isSignedIn) startActivity(Intent(this, DifNetModeActivity::class.java))
            else startActivity(Intent(this, LoginActivity::class.java))
        }
    }
}

package com.autostop.remote.ui

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.autostop.remote.MainActivity
import com.autostop.remote.R
import com.autostop.remote.auth.FirebaseAuthManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch

class DifNetModeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_difnet_mode)

        val auth = FirebaseAuthManager(this)
        val tvEmail = findViewById<TextView>(R.id.tvEmail)
        tvEmail.text = auth.email.ifEmpty { "not signed in" }

        findViewById<MaterialCardView>(R.id.cardAdmin).setOnClickListener {
            startActivity(Intent(this, DeviceListActivity::class.java))
        }
        findViewById<MaterialCardView>(R.id.cardVictim).setOnClickListener {
            startActivity(Intent(this, DifNetVictimActivity::class.java))
        }
        findViewById<MaterialButton>(R.id.btnSignOut).setOnClickListener {
            lifecycleScope.launch {
                auth.signOut()
                startActivity(Intent(this@DifNetModeActivity, MainActivity::class.java))
                finish()
            }
        }
    }
}

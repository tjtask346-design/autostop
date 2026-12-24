package com.autostop.remote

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
    }
}

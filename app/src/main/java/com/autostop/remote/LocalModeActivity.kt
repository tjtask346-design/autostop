package com.autostop.remote

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView

class LocalModeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_local_mode)

        findViewById<MaterialCardView>(R.id.cardAuthor).setOnClickListener {
            startActivity(Intent(this, AuthorActivity::class.java))
        }
        findViewById<MaterialCardView>(R.id.cardClient).setOnClickListener {
            startActivity(Intent(this, ClientActivity::class.java))
        }
    }
}

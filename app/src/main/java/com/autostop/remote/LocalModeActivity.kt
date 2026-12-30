package com.autostop.remote

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity

class LocalModeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_local_mode)

        findViewById<View>(R.id.cardAuthor).setOnClickListener {
            startActivity(Intent(this, AuthorActivity::class.java))
        }
        findViewById<View>(R.id.cardClient).setOnClickListener {
            startActivity(Intent(this, ClientActivity::class.java))
        }
    }
}

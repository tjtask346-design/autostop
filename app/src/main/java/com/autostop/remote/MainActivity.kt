package com.autostop.remote

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashHandler.install(applicationContext)

        val prefs = getSharedPreferences("autostop_mode", Context.MODE_PRIVATE)
        when (prefs.getString("mode", null)) {
            "author" -> { startActivity(Intent(this, AuthorActivity::class.java)); finish(); return }
            "client" -> { startActivity(Intent(this, ClientActivity::class.java)); finish(); return }
        }

        setContentView(R.layout.activity_main)

        findViewById<MaterialCardView>(R.id.cardAuthor).setOnClickListener {
            prefs.edit().putString("mode", "author").apply()
            startActivity(Intent(this, AuthorActivity::class.java))
            finish()
        }
        findViewById<MaterialCardView>(R.id.cardClient).setOnClickListener {
            prefs.edit().putString("mode", "client").apply()
            startActivity(Intent(this, ClientActivity::class.java))
            finish()
        }
    }
}

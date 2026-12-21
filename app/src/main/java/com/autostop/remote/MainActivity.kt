package com.autostop.remote

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashHandler.install(applicationContext)

        val prefs = getSharedPreferences("autostop_mode", Context.MODE_PRIVATE)
        val savedMode = prefs.getString("mode", null)

        // আগেই মোড বেছে নেওয়া থাকলে সরাসরি সেই Activity-তে যাও
        when (savedMode) {
            "author" -> {
                startActivity(Intent(this, AuthorActivity::class.java))
                finish()
                return
            }
            "client" -> {
                startActivity(Intent(this, ClientActivity::class.java))
                finish()
                return
            }
        }

        // প্রথমবার: দুটি মোড দেখানো
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(60, 60, 60, 60)
        }
        layout.addView(TextView(this).apply {
            text = "AutoStop — মোড নির্বাচন করুন"
            textSize = 22f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 40)
        })
        layout.addView(Button(this).apply {
            text = "Admin Mode (নিয়ন্ত্রণকারী ফোন)"
            setOnClickListener {
                prefs.edit().putString("mode", "author").apply()
                startActivity(Intent(this@MainActivity, AuthorActivity::class.java))
                finish()
            }
        })
        layout.addView(Button(this).apply {
            text = "Victim Mode (নিয়ন্ত্রিত ফোন)"
            setOnClickListener {
                prefs.edit().putString("mode", "client").apply()
                startActivity(Intent(this@MainActivity, ClientActivity::class.java))
                finish()
            }
        })
        setContentView(layout)
    }
}

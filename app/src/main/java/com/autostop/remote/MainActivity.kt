package com.autostop.remote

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
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(60, 60, 60, 60)
        }
        layout.addView(TextView(this).apply {
            text = "AutoStop"
            textSize = 28f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 60)
        })
        layout.addView(Button(this).apply {
            text = "Author Mode"
            setOnClickListener {
                startActivity(Intent(this@MainActivity, AuthorActivity::class.java))
            }
        })
        layout.addView(Button(this).apply {
            text = "Client Mode"
            setOnClickListener {
                startActivity(Intent(this@MainActivity, ClientActivity::class.java))
            }
        })
        setContentView(layout)
    }
}

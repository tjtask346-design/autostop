package com.autostop.remote

import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.*
import kotlin.random.Random

class AuthorActivity : AppCompatActivity() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var server: AuthorServer
    private lateinit var statusTv: TextView
    private lateinit var pin: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("autostop_author", MODE_PRIVATE)
        pin = prefs.getString("pin", null) ?: Random.nextInt(1000, 9999).toString().also {
            prefs.edit().putString("pin", it).apply()
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(60, 60, 60, 60)
        }
        layout.addView(TextView(this).apply {
            text = "PIN: $pin"
            textSize = 24f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 30)
        })
        statusTv = TextView(this).apply {
            text = "Waiting for Client..."
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 60)
        }
        layout.addView(statusTv)
        layout.addView(Button(this).apply {
            text = "OFF"
            textSize = 24f
            setOnClickListener {
                if (server.sendOff()) Toast.makeText(this@AuthorActivity,
                    "OFF sent", Toast.LENGTH_SHORT).show()
                else Toast.makeText(this@AuthorActivity,
                    "Client not connected", Toast.LENGTH_SHORT).show()
            }
        })
        setContentView(layout)

        server = AuthorServer(scope, pin,
            onConnected = { ip -> statusTv.text = "Connected: $ip" },
            onDisconnected = { statusTv.text = "Disconnected — waiting" }
        )
        server.start()
        Discovery.announce(scope, android.os.Build.MODEL ?: "phone")
    }

    override fun onDestroy() {
        server.stop()
        scope.cancel()
        super.onDestroy()
    }
}

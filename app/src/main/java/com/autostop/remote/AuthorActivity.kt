package com.autostop.remote

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.*
import kotlin.random.Random

class AuthorActivity : AppCompatActivity() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var server: AuthorServer
    private lateinit var tvStatus: TextView
    private lateinit var tvPin: TextView
    private lateinit var tvIp: TextView
    private lateinit var pin: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_author)
        CrashHandler.install(applicationContext)

        tvStatus = findViewById(R.id.tvStatus)
        tvPin = findViewById(R.id.tvPin)
        tvIp = findViewById(R.id.tvIp)

        val prefs = getSharedPreferences("autostop_author", MODE_PRIVATE)
        pin = prefs.getString("pin", null) ?: Random.nextInt(1000, 9999).toString().also {
            prefs.edit().putString("pin", it).apply()
        }
        tvPin.text = pin

        server = AuthorServer(scope, pin,
            onConnected = { ip -> tvStatus.text = "Connected"; tvIp.text = "Client: $ip" },
            onDisconnected = { tvStatus.text = "Waiting for Victim..."; tvIp.text = "" }
        )
        server.start()
        Discovery.announce(scope, applicationContext, android.os.Build.MODEL ?: "phone")

        findViewById<MaterialButton>(R.id.btnOff).setOnClickListener {
            if (server.sendOff()) Toast.makeText(this, "OFF sent", Toast.LENGTH_SHORT).show()
            else Toast.makeText(this, "Client not connected", Toast.LENGTH_SHORT).show()
        }

        findViewById<MaterialButton>(R.id.btnHome).setOnClickListener { goHome() }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() { goHome() }
        })
    }

    private fun goHome() {
        server.stop()
        getSharedPreferences("autostop_mode", MODE_PRIVATE).edit().remove("mode").apply()
        startActivity(android.content.Intent(this, MainActivity::class.java))
        finish()
    }

    override fun onDestroy() {
        server.stop(); scope.cancel(); super.onDestroy()
    }
}

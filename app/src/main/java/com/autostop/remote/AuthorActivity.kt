package com.autostop.remote

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.*
import kotlin.random.Random

class AuthorActivity : AppCompatActivity() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var server: AuthorServer
    private lateinit var tvStatus: TextView
    private lateinit var tvPin: TextView
    private lateinit var tvIp: TextView
    private lateinit var pin: String
    private var isConnected = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_author)

        tvStatus = findViewById(R.id.tvStatus)
        tvPin = findViewById(R.id.tvPin)
        tvIp = findViewById(R.id.tvIp)

        val prefs = getSharedPreferences("autostop_author", MODE_PRIVATE)
        pin = prefs.getString("pin", null) ?: Random.nextInt(1000, 10000).toString().also {
            prefs.edit().putString("pin", it).apply()
        }
        tvPin.text = pin

        server = AuthorServer(scope, pin,
            onConnected = { ip -> isConnected = true; tvStatus.text = "Connected"; tvIp.text = "Client: $ip" },
            onDisconnected = { isConnected = false; tvStatus.text = "Waiting for Victim..."; tvIp.text = "" },
            onOffResult = { details -> Toast.makeText(this, "Client: $details", Toast.LENGTH_LONG).show() }
        )
        server.start()
        Discovery.announce(scope, applicationContext, android.os.Build.MODEL ?: "phone")

        findViewById<MaterialButton>(R.id.btnOff).setOnClickListener {
            if (!isConnected) {
                Toast.makeText(this, "Client not connected", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            MaterialAlertDialogBuilder(this)
                .setTitle("Send OFF command?")
                .setMessage("This will force-stop all apps on the client and lock its screen.")
                .setPositiveButton("Send OFF") { _, _ ->
                    scope.launch {
                        val (ok, msg) = server.sendOff()
                        if (!ok) {
                            Toast.makeText(this@AuthorActivity, msg, Toast.LENGTH_LONG).show()
                            return@launch
                        }
                        tvStatus.text = "OFF sent, waiting..."
                        val result = server.awaitOffResult(30000)
                        tvStatus.text = if (isConnected) "Connected" else "Waiting for Victim..."
                        if (result != null) {
                            Toast.makeText(this@AuthorActivity, "Client: $result", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(this@AuthorActivity, "No response from client", Toast.LENGTH_LONG).show()
                        }
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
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

package com.autostop.remote

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.autostop.remote.service.AuthorServerService
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.*
import kotlin.random.Random

class AuthorActivity : AppCompatActivity() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var tvStatus: TextView
    private lateinit var tvPin: TextView
    private lateinit var tvIp: TextView
    private lateinit var pin: String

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

        // Start foreground service — keeps server alive across navigation
        val intent = Intent(this, AuthorServerService::class.java)
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent) else startService(intent)

        findViewById<MaterialButton>(R.id.btnOff).setOnClickListener {
            val svc = AuthorServerService.instance
            if (svc == null || !AuthorServerService.isRunning || !svc.isConnected()) {
                Toast.makeText(this, "Client not connected", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            MaterialAlertDialogBuilder(this)
                .setTitle("Send OFF command?")
                .setMessage("This will force-stop all apps on the client and lock its screen.")
                .setPositiveButton("Send OFF") { _, _ ->
                    scope.launch {
                        val (ok, msg) = svc.sendOff()
                        if (!ok) {
                            Toast.makeText(this@AuthorActivity, msg, Toast.LENGTH_LONG).show()
                            return@launch
                        }
                        tvStatus.text = "OFF sent, waiting..."
                        val result = svc.awaitOffResult(30000)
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

    override fun onResume() {
        super.onResume()
        AuthorServerService.statusListener = { status, conn ->
            tvStatus.text = status
            tvIp.text = conn
        }
        AuthorServerService.offResultListener = { details ->
            Toast.makeText(this@AuthorActivity, "Client: $details", Toast.LENGTH_LONG).show()
        }
        val svc = AuthorServerService.instance
        if (svc?.isConnected() == true) {
            tvStatus.text = "Connected"
        } else {
            tvStatus.text = "Waiting for Victim..."
        }
    }

    override fun onPause() {
        super.onPause()
        AuthorServerService.statusListener = null
        AuthorServerService.offResultListener = null
    }

    private fun goHome() {
        // Server runs in background — user can return anytime
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
        // Service NOT stopped — persists across navigation
    }
}

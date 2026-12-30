package com.autostop.remote

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.autostop.remote.service.AuthorServerService
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class AuthorActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private lateinit var tvIp: TextView
    private lateinit var tvPin: TextView
    private lateinit var tvLog: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_author)

        tvStatus = findViewById(R.id.tvStatus)
        tvIp = findViewById(R.id.tvIp)
        tvPin = findViewById(R.id.tvPin)
        tvLog = findViewById(R.id.tvLog)

        AuthorServerService.onStateChanged = { state ->
            runOnUiThread { updateUi(state) }
        }

        findViewById<MaterialButton>(R.id.btnOff).setOnClickListener {
            sendCommand("OFF")
        }
        findViewById<MaterialButton>(R.id.btnLock).setOnClickListener {
            sendCommand("LOCK")
        }
        findViewById<MaterialButton>(R.id.btnExit).setOnClickListener {
            sendCommand("EXIT")
        }
        findViewById<MaterialButton>(R.id.btnRecents).setOnClickListener {
            sendCommand("RECENTS")
        }
        findViewById<MaterialButton>(R.id.btnStatus).setOnClickListener {
            sendCommand("STATUS")
        }
        findViewById<MaterialButton>(R.id.btnHideApp).setOnClickListener {
            sendCommand("HIDE_APP")
        }
        findViewById<MaterialButton>(R.id.btnShowApp).setOnClickListener {
            sendCommand("SHOW_APP")
        }
        findViewById<MaterialButton>(R.id.btnHome).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        val intent = Intent(this, AuthorServerService::class.java)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }

    private fun sendCommand(cmd: String) {
        appendLog("> $cmd")
        lifecycleScope.launch {
            val reply = AuthorServerService.sendCommand(cmd)
            appendLog(reply)
            Toast.makeText(this@AuthorActivity, reply, Toast.LENGTH_SHORT).show()
        }
    }

    private fun appendLog(line: String) {
        val current = tvLog.text?.toString().orEmpty()
        val updated = if (current == "Ready." || current.isBlank()) line else "$current\n$line"
        tvLog.text = updated.lines().takeLast(8).joinToString("\n")
    }

    private fun updateUi(state: AuthorServerService.ServerState) {
        tvPin.text = state.pin
        tvIp.text = if (state.ip.isNotEmpty()) "IP: ${state.ip}:${state.port}" else ""
        tvStatus.text = when {
            state.clientConnected -> "Connected to Victim"
            state.running -> "Listening for Victim..."
            else -> "Starting..."
        }
    }

    override fun onDestroy() {
        AuthorServerService.onStateChanged = null
        super.onDestroy()
    }
}

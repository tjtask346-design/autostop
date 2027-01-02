package com.autostop.remote

import android.content.Context
import android.content.Intent
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.format.Formatter
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.autostop.remote.service.AuthorServerService
import com.google.android.material.button.MaterialButton
import java.net.Socket
import java.util.concurrent.Executors
import kotlin.random.Random

class AuthorActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private lateinit var tvIp: TextView
    private lateinit var tvPin: TextView
    private lateinit var tvLog: TextView

    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val defaultPort = 8989

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_author)

        tvStatus = findViewById(R.id.tvStatus)
        tvIp = findViewById(R.id.tvIp)
        tvPin = findViewById(R.id.tvPin)
        tvLog = findViewById(R.id.tvLog)

        tvStatus.text = "Connection..."
        val ip = currentWifiIp()
        tvIp.text = if (ip.isNotEmpty()) "IP: $ip:$defaultPort" else "IP: unavailable"
        tvPin.text = readOrCreateAuthorPin()

        findViewById<MaterialButton>(R.id.btnOff).setOnClickListener { sendCommand("OFF") }
        findViewById<MaterialButton>(R.id.btnLock).setOnClickListener { sendCommand("LOCK") }
        findViewById<MaterialButton>(R.id.btnExit).setOnClickListener { sendCommand("EXIT") }
        findViewById<MaterialButton>(R.id.btnRecents).setOnClickListener { sendCommand("RECENTS") }
        findViewById<MaterialButton>(R.id.btnStatus).setOnClickListener { sendCommand("STATUS") }
        findViewById<MaterialButton>(R.id.btnHideApp).setOnClickListener { sendCommand("HIDE_APP") }
        findViewById<MaterialButton>(R.id.btnShowApp).setOnClickListener { sendCommand("SHOW_APP") }
        findViewById<MaterialButton?>(R.id.btnPrank)?.setOnClickListener { com.autostop.remote.ui.PrankControlActivity.launchSameNet(this) }
        findViewById<MaterialButton>(R.id.btnHome).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        val serviceIntent = Intent(this, AuthorServerService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
    }

    private fun readOrCreateAuthorPin(): String {
        val prefs = getSharedPreferences("autostop_author", Context.MODE_PRIVATE)
        val existing = prefs.getString("pin", null)?.trim()
        if (!existing.isNullOrEmpty() && existing.matches(Regex("\\d{4}"))) {
            return existing
        }
        val generated = Random.nextInt(1000, 10000).toString()
        prefs.edit().putString("pin", generated).apply()
        return generated
    }

    private fun currentWifiIp(): String {
        return try {
            val wm = applicationContext.getSystemService(WIFI_SERVICE) as WifiManager
            @Suppress("DEPRECATION")
            Formatter.formatIpAddress(wm.connectionInfo.ipAddress)
        } catch (_: Exception) {
            ""
        }
    }

        private fun sendCommand(cmd: String) {
        appendLog("> $cmd")
        val svc = AuthorServerService.instance
        if (svc == null || !AuthorServerService.isRunning) {
            val msg = "FAIL: AuthorServerService not running"
            appendLog(msg)
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            return
        }
        executor.execute {
            val reply = try {
                val res = kotlinx.coroutines.runBlocking { svc.sendCommand(cmd) }
                if (res.first) "OK: ${res.second}" else "FAIL: ${res.second}"
            } catch (e: Exception) {
                "FAIL: ${e.message ?: "send error"}"
            }
            mainHandler.post {
                appendLog(reply)
                Toast.makeText(this@AuthorActivity, reply, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun appendLog(line: String) {
        val current = tvLog.text?.toString().orEmpty()
        val updated = if (current == "Ready." || current.isBlank()) line else "$current\n$line"
        tvLog.text = updated.lines().takeLast(8).joinToString("\n")
    }
    override fun onResume() {
        super.onResume()
        val svc = AuthorServerService.instance
        setVictimStatus(tvStatus, svc?.isConnected() == true)
        AuthorServerService.statusListener = { status, _ ->
            setVictimStatus(tvStatus, status == "Connected")
        }
    }


    override fun onDestroy() {
        if (AuthorServerService.statusListener != null) {
            AuthorServerService.statusListener = null
        }
        executor.shutdownNow()
        super.onDestroy()
    }
    private fun setVictimStatus(tvStatus: android.widget.TextView?, connected: Boolean) {
        tvStatus ?: return
        runOnUiThread {
            if (connected) {
                tvStatus.text = "✓ Connected"
                tvStatus.setTextColor(android.graphics.Color.parseColor("#32FF91"))
            } else {
                tvStatus.text = "Connection..."
                tvStatus.setTextColor(android.graphics.Color.parseColor("#FFC928"))
            }
        }
    }

}

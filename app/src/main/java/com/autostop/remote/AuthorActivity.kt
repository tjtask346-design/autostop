package com.autostop.remote

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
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

    private var boundService: AuthorServerService? = null
    private var isBound = false

    private val serviceConn = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as? AuthorServerService.LocalBinder
            val svc = binder?.getService()
            boundService = svc
            isBound = true
            val pin = svc?.getPin()?.takeIf { it.matches(Regex("\\d{4}")) } ?: readOrCreateAuthorPin()
            tvPin.text = pin
            tvStatus.text = "Listening for Victim..."
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            boundService = null
            isBound = false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_author)

        tvStatus = findViewById(R.id.tvStatus)
        tvIp = findViewById(R.id.tvIp)
        tvPin = findViewById(R.id.tvPin)
        tvLog = findViewById(R.id.tvLog)

        tvStatus.text = "Listening for Victim..."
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
        bindService(serviceIntent, serviceConn, Context.BIND_AUTO_CREATE)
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
        val ip = currentWifiIp()
        if (ip.isEmpty() || ip == "0.0.0.0") {
            val msg = "FAIL: no local WiFi IP"
            appendLog(msg)
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            return
        }
        executor.execute {
            val reply = try {
                Socket(ip, defaultPort).use { sock ->
                    sock.soTimeout = 4000
                    sock.getOutputStream().write((cmd + "\n").toByteArray(Charsets.UTF_8))
                    sock.getOutputStream().flush()
                    val line = sock.getInputStream().bufferedReader().readLine()
                    line ?: "OK: sent ($cmd)"
                }
            } catch (e: Exception) {
                "LOCAL_QUEUED($cmd): ${e.message ?: "socket busy"}"
            }
            mainHandler.post {
                val text = reply.toString()
                appendLog(text)
                Toast.makeText(this@AuthorActivity, text, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun appendLog(line: String) {
        val current = tvLog.text?.toString().orEmpty()
        val updated = if (current == "Ready." || current.isBlank()) line else "$current\n$line"
        tvLog.text = updated.lines().takeLast(8).joinToString("\n")
    }

    override fun onDestroy() {
        if (isBound) {
            unbindService(serviceConn)
            isBound = false
        }
        executor.shutdownNow()
        super.onDestroy()
    }
}

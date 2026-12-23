package com.autostop.remote

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.autostop.remote.admin.AdminReceiver
import com.autostop.remote.service.ClientService
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class ClientActivity : AppCompatActivity() {
    private lateinit var tvStatus: TextView
    private lateinit var tvConnection: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_client)
        CrashHandler.install(applicationContext)

        val prefs = getSharedPreferences("autostop", Context.MODE_PRIVATE)
        val etPin = findViewById<TextInputEditText>(R.id.etPin)
        tvStatus = findViewById(R.id.tvStatus)
        tvConnection = findViewById(R.id.tvConnection)
        etPin.setText(prefs.getString("pin", ""))

        if (ClientService.isRunning) {
            tvStatus.text = "Service running"
            tvConnection.text = "Searching for Author..."
        }

        findViewById<MaterialButton>(R.id.btnStart).setOnClickListener {
            val p = etPin.text.toString().trim()
            if (p.length != 4) {
                Toast.makeText(this, "Enter 4-digit PIN", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            prefs.edit().putString("pin", p).putBoolean("is_client", true).apply()
            val i = Intent(this, ClientService::class.java)
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
            tvStatus.text = "Service running"
            tvConnection.text = "Searching for Author..."
            Toast.makeText(this, "Service started", Toast.LENGTH_SHORT).show()
        }

        findViewById<MaterialButton>(R.id.btnStop).setOnClickListener {
            stopService(Intent(this, ClientService::class.java))
            tvStatus.text = "Service stopped"
            tvConnection.text = ""
            Toast.makeText(this, "Service stopped", Toast.LENGTH_SHORT).show()
        }

        findViewById<MaterialButton>(R.id.btnHome).setOnClickListener {
            stopService(Intent(this, ClientService::class.java))
            getSharedPreferences("autostop_mode", MODE_PRIVATE).edit().remove("mode").apply()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        findViewById<MaterialButton>(R.id.btnShizuku).setOnClickListener {
            ShizukuHelper.requestPermission(this)
        }
        findViewById<MaterialButton>(R.id.btnAdmin).setOnClickListener {
            val i = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN,
                    ComponentName(this@ClientActivity, AdminReceiver::class.java))
                putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                    "AutoStop needs permission to lock screen")
            }
            startActivity(i)
        }
        findViewById<MaterialButton>(R.id.btnBattery).setOnClickListener {
            val i = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                .setData(android.net.Uri.parse("package:$packageName"))
            try { startActivity(i) } catch (_: Exception) {}
        }
    }

    override fun onResume() {
        super.onResume()
        ClientService.statusListener = { status, conn ->
            tvStatus.text = status
            tvConnection.text = conn
        }
        if (ClientService.isRunning) {
            tvStatus.text = "Service running"
        }
    }

    override fun onPause() {
        super.onPause()
        ClientService.statusListener = null
    }
}

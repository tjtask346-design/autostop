package com.autostop.remote

import android.Manifest
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.autostop.remote.admin.AdminReceiver
import com.autostop.remote.service.ClientService
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import rikka.shizuku.Shizuku

class ClientActivity : AppCompatActivity() {
    private lateinit var tvStatus: TextView
    private lateinit var tvConnection: TextView

    private val notifPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    private val shizukuPermListener = Shizuku.OnRequestPermissionResultListener { code, result ->
        if (code == ShizukuHelper.REQ_CODE) {
            Toast.makeText(this,
                if (result == PackageManager.PERMISSION_GRANTED) "Shizuku granted" else "Shizuku denied",
                Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_client)

        val prefs = getSharedPreferences("autostop", Context.MODE_PRIVATE)
        val etPin = findViewById<TextInputEditText>(R.id.etPin)
        tvStatus = findViewById(R.id.tvStatus)
        tvConnection = findViewById(R.id.tvConnection)
        etPin.setText(prefs.getString("pin", ""))

        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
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
            tvConnection.text = "Searching for Admin on WiFi..."
        }
        findViewById<MaterialButton>(R.id.btnStop).setOnClickListener {
            stopService(Intent(this, ClientService::class.java))
            prefs.edit().putBoolean("is_client", false).apply()
            tvStatus.text = "Service stopped"
            tvConnection.text = ""
        }
        findViewById<MaterialButton>(R.id.btnHome).setOnClickListener { finish() }

        findViewById<MaterialButton>(R.id.btnAccessibility).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        findViewById<MaterialButton>(R.id.btnAdmin).setOnClickListener {
            val i = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN,
                    ComponentName(this@ClientActivity, AdminReceiver::class.java))
                putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                    "AutoStop needs device admin to lock screen")
            }
            startActivity(i)
        }
        findViewById<MaterialButton>(R.id.btnShizuku).setOnClickListener {
            if (!ShizukuHelper.isBinderAlive()) {
                Toast.makeText(this, "Shizuku app not running", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            if (ShizukuHelper.isPermissionGranted()) {
                Toast.makeText(this, "Shizuku already granted", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            ShizukuHelper.requestPermission()
        }
        findViewById<MaterialButton>(R.id.btnBattery).setOnClickListener {
            val i = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                .setData(android.net.Uri.parse("package:$packageName"))
            try { startActivity(i) } catch (_: Exception) {}
        }
    }

    override fun onResume() {
        super.onResume()
        ClientService.statusListener = { status, conn -> tvStatus.text = status; tvConnection.text = conn }
        try { Shizuku.addRequestPermissionResultListener(shizukuPermListener) } catch (_: Exception) {}
        if (ClientService.isRunning) tvStatus.text = "Service running"
    }

    override fun onPause() {
        super.onPause()
        ClientService.statusListener = null
        try { Shizuku.removeRequestPermissionResultListener(shizukuPermListener) } catch (_: Exception) {}
    }
}

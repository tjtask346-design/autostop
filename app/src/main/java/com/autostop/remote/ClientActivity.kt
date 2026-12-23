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
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.autostop.remote.admin.AdminReceiver
import com.autostop.remote.service.ClientService
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class ClientActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_client)

        // ব্যাক বাটন → মোড সিলেকশন স্ক্রিনে ফেরা
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                getSharedPreferences("autostop_mode", MODE_PRIVATE).edit().remove("mode").apply()
                startActivity(android.content.Intent(this@ClientActivity, MainActivity::class.java))
                finish()
            }
        })
        CrashHandler.install(applicationContext)

        val prefs = getSharedPreferences("autostop", Context.MODE_PRIVATE)
        val etPin = findViewById<TextInputEditText>(R.id.etPin)
        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        val tvConnection = findViewById<TextView>(R.id.tvConnection)
        etPin.setText(prefs.getString("pin", ""))

        findViewById<MaterialButton>(R.id.btnStart).setOnClickListener {
            val p = etPin.text.toString().trim()
            if (p.length != 4) {
                Toast.makeText(this, "৪ ডিজিটের PIN দিন", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            prefs.edit().putString("pin", p).putBoolean("is_client", true).apply()
            val i = Intent(this, ClientService::class.java)
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
            tvStatus.text = "▶️ Service চালু হয়েছে"
            tvConnection.text = "Author খোঁজা হচ্ছে..."
            Toast.makeText(this, "✅ Service started", Toast.LENGTH_SHORT).show()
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
}

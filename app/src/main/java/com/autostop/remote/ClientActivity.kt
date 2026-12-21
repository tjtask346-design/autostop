package com.autostop.remote

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.autostop.remote.admin.AdminReceiver
import com.autostop.remote.service.ClientService

class ClientActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        CrashHandler.install(applicationContext)
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("autostop", Context.MODE_PRIVATE)
        val savedPin = prefs.getString("pin", "")

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(60, 60, 60, 60)
        }
        layout.addView(TextView(this).apply {
            text = "Client Setup"
            textSize = 24f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 30)
        })
        val pinEt = EditText(this).apply {
            hint = "Author PIN (৪ ডিজিট)"
            setText(savedPin)
        }
        layout.addView(pinEt)

        layout.addView(Button(this).apply {
            text = "Save & Start Service"
            setOnClickListener {
                val p = pinEt.text.toString().trim()
                if (p.length != 4) {
                    Toast.makeText(this@ClientActivity,
                        "৪ ডিজিটের PIN দিন", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                prefs.edit().putString("pin", p).putBoolean("is_client", true).apply()
                val i = Intent(this@ClientActivity, ClientService::class.java)
                if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
                Toast.makeText(this@ClientActivity,
                    "Service started", Toast.LENGTH_SHORT).show()
            }
        })

        layout.addView(Button(this).apply {
            text = "Grant Shizuku Permission"
            setOnClickListener { ShizukuHelper.requestPermission(this@ClientActivity) }
        })

        layout.addView(Button(this).apply {
            text = "Enable Device Admin (Screen Lock)"
            setOnClickListener {
                val i = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                    putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN,
                        ComponentName(this@ClientActivity, AdminReceiver::class.java))
                    putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                        "AutoStop-কে স্ক্রিন লক করার অনুমতি দিন")
                }
                startActivity(i)
            }
        })

        layout.addView(Button(this).apply {
            text = "Disable Battery Optimization"
            setOnClickListener {
                val i = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                    .setData(android.net.Uri.parse("package:$packageName"))
                try { startActivity(i) } catch (_: Exception) {}
            }
        })

        setContentView(layout)
    }
}

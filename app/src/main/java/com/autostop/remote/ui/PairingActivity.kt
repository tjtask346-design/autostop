package com.autostop.remote.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.autostop.remote.R
import com.autostop.remote.data.DeviceRepository
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class PairingActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pairing)

        val repo = DeviceRepository(this)
        val etCode = findViewById<TextInputEditText>(R.id.etCode)

        findViewById<MaterialButton>(R.id.btnRedeem).setOnClickListener {
            val code = etCode.text.toString().trim().uppercase()
            if (code.length != 6) {
                Toast.makeText(this, "Enter 6-character code", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            lifecycleScope.launch {
                val r = repo.redeemPairingCode(code)
                if (r.isSuccess) {
                    Toast.makeText(this@PairingActivity,
                        "Pairing request sent. Wait for target to approve.",
                        Toast.LENGTH_LONG).show()
                    etCode.text?.clear()
                    finish()
                } else {
                    Toast.makeText(this@PairingActivity,
                        "Failed: ${r.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
        findViewById<MaterialButton>(R.id.btnBack).setOnClickListener { finish() }
    }
}

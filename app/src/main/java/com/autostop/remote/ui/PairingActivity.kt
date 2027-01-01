package com.autostop.remote.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.autostop.remote.R
import com.autostop.remote.data.DeviceRepository
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class PairingActivity : AppCompatActivity() {
    private lateinit var etCode: TextInputEditText
    private lateinit var btnRedeem: MaterialButton
    private val repo by lazy { DeviceRepository(this) }

    private var isRedeeming = false
    private var lastScannedCode = ""

    private val scanLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val text = result.data?.getStringExtra(QRScannerActivity.EXTRA_SCAN_RESULT)
            val normalized = text?.trim()?.uppercase().orEmpty()
            if (normalized.isNotEmpty()) {
                etCode.setText(normalized)
                Toast.makeText(this, "QR scanned", Toast.LENGTH_SHORT).show()
                if (normalized.length == 6 && normalized != lastScannedCode) {
                    lastScannedCode = normalized
                    redeemCode(normalized)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pairing)

        etCode = findViewById(R.id.etCode)
        btnRedeem = findViewById(R.id.btnRedeem)

        findViewById<MaterialButton>(R.id.btnScanQR).setOnClickListener {
            lastScannedCode = ""
            scanLauncher.launch(Intent(this, QRScannerActivity::class.java))
        }

        btnRedeem.setOnClickListener {
            val code = etCode.text?.toString()?.trim()?.uppercase().orEmpty()
            redeemCode(code)
        }

        findViewById<MaterialButton>(R.id.btnBack).setOnClickListener { finish() }
    }

    private fun redeemCode(code: String) {
        if (code.length != 6) {
            Toast.makeText(this, "Enter 6-character code", Toast.LENGTH_SHORT).show()
            return
        }
        if (isRedeeming) return
        isRedeeming = true
        btnRedeem.isEnabled = false

        lifecycleScope.launch {
            val r = repo.redeemPairingCode(code)
            if (r.isSuccess) {
                Toast.makeText(
                    this@PairingActivity,
                    "Pairing request sent. Wait for target to approve.",
                    Toast.LENGTH_LONG
                ).show()
                etCode.text?.clear()
                finish()
            } else {
                isRedeeming = false
                btnRedeem.isEnabled = true
                Toast.makeText(
                    this@PairingActivity,
                    "Failed: ${r.exceptionOrNull()?.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}

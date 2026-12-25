package com.autostop.remote.ui

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.autostop.remote.QRCodeHelper
import com.autostop.remote.R
import com.autostop.remote.data.DeviceRepository
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import kotlinx.coroutines.launch

class PairingActivity : AppCompatActivity() {
    private lateinit var etCode: TextInputEditText

    private val scanLauncher = registerForActivityResult(ScanContract()) { result ->
        if (result.contents != null) {
            etCode.setText(result.contents.uppercase())
            Toast.makeText(this, "QR scanned", Toast.LENGTH_SHORT).show()
        }
    }

    private val cameraPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchScanner()
        else Toast.makeText(this, "Camera permission required", Toast.LENGTH_SHORT).show()
    }

    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri == null) return@registerForActivityResult
        try {
            val bmp = contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it)
            }
            if (bmp == null) {
                Toast.makeText(this, "Could not load image", Toast.LENGTH_SHORT).show()
                return@registerForActivityResult
            }
            val decoded = QRCodeHelper.decode(bmp)
            if (decoded != null) {
                etCode.setText(decoded.uppercase())
                Toast.makeText(this, "QR decoded from image", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "No QR found in image", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Decode failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pairing)

        val repo = DeviceRepository(this)
        etCode = findViewById(R.id.etCode)

        findViewById<MaterialButton>(R.id.btnScanQR).setOnClickListener {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
                launchScanner()
            } else {
                cameraPermLauncher.launch(Manifest.permission.CAMERA)
            }
        }

        findViewById<MaterialButton>(R.id.btnGallery).setOnClickListener {
            galleryLauncher.launch("image/*")
        }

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

    private fun launchScanner() {
        val opts = ScanOptions()
            .setDesiredBarcodeFormats(ScanOptions.QR_CODE)
            .setPrompt("Scan pairing QR")
            .setBeepEnabled(false)
            .setOrientationLocked(false)
        scanLauncher.launch(opts)
    }
}

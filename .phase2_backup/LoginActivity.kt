package com.autostop.remote.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.autostop.remote.R
import com.autostop.remote.auth.FirebaseAuthManager
import com.autostop.remote.data.DeviceRepository
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private lateinit var authManager: FirebaseAuthManager
    private lateinit var progressBar: ProgressBar
    private lateinit var tvError: TextView

    private val signInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        progressBar.visibility = View.VISIBLE
        tvError.visibility = View.GONE
        lifecycleScope.launch {
            val r = authManager.handleSignInResult(result.data)
            if (r.isSuccess) {
                try { DeviceRepository(this@LoginActivity).registerDevice() } catch (_: Exception) {}
                startActivity(Intent(this@LoginActivity, DifNetModeActivity::class.java))
                finish()
            } else {
                progressBar.visibility = View.GONE
                tvError.text = "Sign-in failed: ${r.exceptionOrNull()?.message ?: "unknown"}"
                tvError.visibility = View.VISIBLE
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        authManager = FirebaseAuthManager(this)

        if (authManager.isSignedIn) {
            startActivity(Intent(this, DifNetModeActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_login)
        progressBar = findViewById(R.id.progressBar)
        tvError = findViewById(R.id.tvError)
        findViewById<MaterialButton>(R.id.btnGoogleSignIn).setOnClickListener {
            tvError.visibility = View.GONE
            try {
                signInLauncher.launch(authManager.signInIntent())
            } catch (e: Exception) {
                tvError.text = "Google Play Services unavailable: ${e.message}"
                tvError.visibility = View.VISIBLE
            }
        }
    }
}

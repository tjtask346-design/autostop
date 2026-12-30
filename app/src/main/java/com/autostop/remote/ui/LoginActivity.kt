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
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.common.api.ApiException
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_NEXT_MODE = "extra_next_mode"
    }

    private lateinit var auth: FirebaseAuthManager
    private lateinit var progress: ProgressBar
    private lateinit var tvError: TextView
    private lateinit var btnSignIn: MaterialButton
    private var openDifNetAfterLogin = false

    private val googleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            val idToken = account.idToken
            if (idToken == null) {
                showError("Google sign-in did not return an ID token.")
                return@registerForActivityResult
            }
            lifecycleScope.launch {
                val res = auth.signInWithGoogleIdToken(idToken)
                progress.visibility = View.GONE
                btnSignIn.isEnabled = true
                if (res.isSuccess) {
                    routeAfterAuth()
                } else {
                    showError(res.exceptionOrNull()?.message ?: "Firebase sign-in failed.")
                }
            }
        } catch (e: ApiException) {
            progress.visibility = View.GONE
            btnSignIn.isEnabled = true
            showError("Google sign-in cancelled or failed (code ${e.statusCode}).")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        openDifNetAfterLogin = intent.getBooleanExtra(EXTRA_NEXT_MODE, false)
        auth = FirebaseAuthManager(this)
        progress = findViewById(R.id.progressBar)
        tvError = findViewById(R.id.tvError)
        btnSignIn = findViewById(R.id.btnGoogleSignIn)

        if (auth.isSignedIn && openDifNetAfterLogin) {
            routeAfterAuth()
            return
        }

        btnSignIn.setOnClickListener {
            tvError.visibility = View.GONE
            progress.visibility = View.VISIBLE
            btnSignIn.isEnabled = false
            val client = auth.getGoogleSignInClient()
            client.signOut().addOnCompleteListener {
                googleLauncher.launch(client.signInIntent)
            }
        }
    }

    private fun showError(msg: String) {
        tvError.text = msg
        tvError.visibility = View.VISIBLE
    }

    private fun routeAfterAuth() {
        val target = if (openDifNetAfterLogin) DifNetModeActivity::class.java else DeviceListActivity::class.java
        startActivity(Intent(this, target))
        finish()
    }
}

package com.autostop.remote.ui
import com.autostop.remote.ui.components.LoginPlushOverlay
import com.autostop.remote.ui.components.PlushScreenConfig
import androidx.compose.foundation.layout.Box

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.autostop.remote.auth.FirebaseAuthManager
import com.autostop.remote.data.DeviceRepository
import com.autostop.remote.ui.components.FeltBackground
import com.autostop.remote.ui.components.FeltButton
import com.autostop.remote.ui.theme.FeltColors
import com.autostop.remote.ui.theme.FeltTheme
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private lateinit var authManager: FirebaseAuthManager

    private var isLoading by mutableStateOf(false)
    private var errorText by mutableStateOf<String?>(null)

    private val signInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isLoading = true
        errorText = null
        lifecycleScope.launch {
            val r = authManager.handleSignInResult(result.data)
            if (r.isSuccess) {
                try { DeviceRepository(this@LoginActivity).registerDevice() } catch (_: Exception) {}
                startActivity(Intent(this@LoginActivity, DifNetModeActivity::class.java))
                finish()
            } else {
                isLoading = false
                errorText = "Sign-in failed: ${r.exceptionOrNull()?.message ?: "unknown"}"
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

        setContent {
            FeltTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                LoginScreen(
                    isLoading = isLoading,
                    errorText = errorText,
                    onSignInClick = {
                        errorText = null
                        try {
                            signInLauncher.launch(authManager.signInIntent())
                        } catch (e: Exception) {
                            errorText = "Google Play Services unavailable: ${e.message}"
                        }
                    },
                )
                    if (PlushScreenConfig.USE_PLUSH_OVERLAY) {
                        LoginPlushOverlay(onSignInClick = {})
                    }
                }
            }
        }
    }

    @Composable
    private fun LoginScreen(
        isLoading: Boolean,
        errorText: String?,
        onSignInClick: () -> Unit,
    ) {
        FeltBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .padding(horizontal = 32.dp, vertical = 32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "AutoStop Cloud",
                    style = MaterialTheme.typography.headlineLarge,
                    color = FeltColors.DeepNavy,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Sign in to enable cross-network control",
                    style = MaterialTheme.typography.bodyMedium,
                    color = FeltColors.MutedSlate,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(48.dp))

                FeltButton(
                    text = "Sign in with Google",
                    onClick = onSignInClick,
                    color = FeltColors.AccentSky,
                    enabled = !isLoading,
                )

                if (isLoading) {
                    Spacer(Modifier.height(24.dp))
                    CircularProgressIndicator(
                        modifier = Modifier.size(36.dp),
                        color = FeltColors.AccentSky,
                        strokeWidth = 3.dp,
                    )
                }

                if (!errorText.isNullOrEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = errorText,
                        style = MaterialTheme.typography.bodySmall,
                        color = FeltColors.SoftRed,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

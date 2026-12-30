package com.autostop.remote

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import com.autostop.remote.auth.FirebaseAuthManager
import com.autostop.remote.ui.DifNetModeActivity
import com.autostop.remote.ui.HomeScreen
import com.autostop.remote.ui.LoginActivity
import com.autostop.remote.ui.theme.AutoStopTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        val auth = FirebaseAuthManager(this)

        setContent {
            AutoStopTheme {
                HomeScreen(
                    onSameNet = {
                        startActivity(Intent(this, LocalModeActivity::class.java))
                    },
                    onDifNet = {
                        if (auth.isSignedIn) {
                            startActivity(Intent(this, DifNetModeActivity::class.java))
                        } else {
                            val intent = Intent(this, LoginActivity::class.java).apply {
                                putExtra(LoginActivity.EXTRA_NEXT_MODE, true)
                            }
                            startActivity(intent)
                        }
                    }
                )
            }
        }
    }
}

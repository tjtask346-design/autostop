package com.autostop.remote.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.lifecycleScope
import com.autostop.remote.DifNetModeScreen
import com.autostop.remote.MainActivity
import com.autostop.remote.auth.FirebaseAuthManager
import com.autostop.remote.ui.theme.AutoStopTheme
import kotlinx.coroutines.launch

class DifNetModeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val auth = FirebaseAuthManager(this)

        setContent {
            AutoStopTheme {
                DifNetModeScreen(
                    email = auth.email.ifEmpty { "not signed in" },
                    onAdminClick = {
                        startActivity(
                            Intent(this@DifNetModeActivity, DeviceListActivity::class.java)
                        )
                    },
                    onVictimClick = {
                        startActivity(
                            Intent(this@DifNetModeActivity, DifNetVictimActivity::class.java)
                        )
                    },
                    onSignOutClick = {
                        lifecycleScope.launch {
                            auth.signOut()
                            startActivity(
                                Intent(this@DifNetModeActivity, MainActivity::class.java)
                            )
                            finish()
                        }
                    }
                )
            }
        }
    }
}

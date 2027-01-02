package com.autostop.remote

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.autostop.remote.ui.theme.AutoStopTheme

class LocalModeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            AutoStopTheme {
                SameNetModeScreen(
                    onAdminClick = {
                        startActivity(
                            Intent(this@LocalModeActivity, AuthorActivity::class.java)
                        )
                    },
                    onVictimClick = {
                        startActivity(
                            Intent(this@LocalModeActivity, ClientActivity::class.java)
                        )
                    }
                )
            }
        }
    }
}

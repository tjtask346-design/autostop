package com.autostop.remote

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.autostop.remote.ui.DifNetModeActivity
import com.autostop.remote.ui.HomeScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HomeScreen(
                onSameNet = {
                    startActivity(Intent(this, LocalModeActivity::class.java))
                },
                onDifNet = {
                    startActivity(Intent(this, DifNetModeActivity::class.java))
                }
            )
        }
    }
}

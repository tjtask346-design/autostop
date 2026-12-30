package com.autostop.remote.operator

import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class OperatorVictimActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val operatorName = intent.getStringExtra("operator_name") ?: "OPERATOR"
        setContent {
            OperatorVictimScreen(
                operatorName = operatorName,
                onSecretExit = { finish() }
            )
        }
    }
}

class OperatorAdminActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OperatorAdminScreen(
                connected = OperatorBridge.sender != null,
                onClose = { finish() }
            )
        }
    }
}

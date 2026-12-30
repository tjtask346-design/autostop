package com.autostop.remote.operator

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OperatorAdminScreen(
    connected: Boolean = true,
    onClose: () -> Unit = {}
) {
    var peerModel by remember { mutableStateOf("Waiting for device...") }
    var peerBattery by remember { mutableStateOf(-1) }
    var blackoutOn by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf("") }
    var sentTyping by remember { mutableStateOf(false) }
    val history = remember { mutableStateListOf<String>() }

    DisposableEffect(Unit) {
        val listener: (OperatorMessage) -> Unit = { msg ->
            if (msg is OperatorMessage.Status) {
                peerModel = "${msg.model} (Android ${msg.android})"
                peerBattery = msg.battery
            }
        }
        OperatorBridge.addListener(listener)
        onDispose { OperatorBridge.removeListener(listener) }
    }

    // Typing debounce: true on start, false 2s after stopping
    LaunchedEffect(draft) {
        if (draft.isNotEmpty()) {
            if (!sentTyping) {
                sentTyping = true
                OperatorBridge.send(OperatorMessage.Typing(true))
            }
            delay(2000L)
            if (sentTyping) {
                sentTyping = false
                OperatorBridge.send(OperatorMessage.Typing(false))
            }
        } else if (sentTyping) {
            sentTyping = false
            OperatorBridge.send(OperatorMessage.Typing(false))
        }
    }

    fun sendText(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        if (sentTyping) {
            sentTyping = false
            OperatorBridge.send(OperatorMessage.Typing(false))
        }
        OperatorBridge.send(OperatorMessage.Msg(clean))
        history.add(0, clean)
    }

    val batteryLabel = if (peerBattery >= 0) "$peerBattery%" else "?"
    val readyMessages = listOf(
        "hello. nice phone.",
        "আমি তোকে দেখতে পাচ্ছি",
        "battery $batteryLabel ... charge দে",
        "পিছনে তাকা"
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFF4F6F8)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("OPERATOR Control", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                    Text(
                        text = if (connected) "SameNet: Connected" else "SameNet: Disconnected",
                        fontSize = 13.sp,
                        color = if (connected) Color(0xFF047857) else Color(0xFFB91C1C)
                    )
                    Text("Device: $peerModel • Battery: $batteryLabel", fontSize = 13.sp, color = Color(0xFF374151))
                }
                OutlinedButton(onClick = onClose) { Text("Close") }
            }

            Button(
                onClick = {
                    OperatorBridge.send(OperatorMessage.Start)
                    history.add(0, "[START PRANK]")
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("START PRANK", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Type message...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        sendText(draft)
                        draft = ""
                    },
                    modifier = Modifier.height(56.dp)
                ) {
                    Text("Send")
                }
            }

            Text("Ready messages", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF374151))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                readyMessages.forEach { preset ->
                    OutlinedButton(onClick = { sendText(preset) }) {
                        Text(preset, fontSize = 12.sp)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        OperatorBridge.send(OperatorMessage.Glitch)
                        history.add(0, "[GLITCH]")
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("GLITCH") }

                OutlinedButton(
                    onClick = {
                        blackoutOn = !blackoutOn
                        OperatorBridge.send(OperatorMessage.Blackout(blackoutOn))
                        history.add(0, if (blackoutOn) "[BLACKOUT ON]" else "[BLACKOUT OFF]")
                    },
                    modifier = Modifier.weight(1f)
                ) { Text(if (blackoutOn) "BLACKOUT OFF" else "BLACKOUT ON") }

                Button(
                    onClick = {
                        OperatorBridge.send(OperatorMessage.Reveal)
                        history.add(0, "[REVEAL]")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                    modifier = Modifier.weight(1f)
                ) { Text("REVEAL") }

                Button(
                    onClick = {
                        OperatorBridge.send(OperatorMessage.Stop)
                        history.add(0, "[STOP]")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                    modifier = Modifier.weight(1f)
                ) { Text("STOP") }
            }

            Text("Sent history", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF374151))
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color.White, RoundedCornerShape(8.dp))
                    .border(BorderStroke(1.dp, Color(0xFFE5E7EB)), RoundedCornerShape(8.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(history) { item ->
                    Text(item, fontSize = 13.sp, color = Color(0xFF111827))
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
        }
    }
}

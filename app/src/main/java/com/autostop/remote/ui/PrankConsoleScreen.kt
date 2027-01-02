package com.autostop.remote.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF04120A)
private val CardBg = Color(0xFF0A1F12)
private val CardBorder = Color(0xFF1E5C38)
private val Neon = Color(0xFF2EE66B)
private val OnBg = Color(0xFF0E3A1E)
private val OffBg = Color(0xFF141A16)
private val OffBorder = Color(0xFF3A4540)
private val White = Color(0xFFF2F7F3)
private val Muted = Color(0xFF8FA898)
private val Dim = Color(0xFF5F7A68)
private val InputBg = Color(0xFF06160C)

@Composable
fun PrankConsoleScreen(
    target: String,
    status: String,
    enabled: Boolean,
    onBack: () -> Unit,
    onPrankOn: () -> Unit,
    onPrankOff: () -> Unit,
    onSend: (String) -> Unit
) {
    var message by remember { mutableStateOf("") }
    var isOn by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(18.dp))

        Text(
            text = "←",
            color = White,
            fontSize = 26.sp,
            modifier = Modifier.clickable { onBack() }
        )

        Spacer(Modifier.height(14.dp))

        Text(
            text = "Prank Console",
            color = White,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = target,
            color = Muted,
            fontSize = 15.sp
        )

        Spacer(Modifier.height(28.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(CardBg)
                .border(1.dp, CardBorder, RoundedCornerShape(20.dp))
                .padding(18.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                // PRANK ON
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(96.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isOn) OnBg else OffBg)
                        .border(
                            1.dp,
                            if (isOn) Neon else OffBorder,
                            RoundedCornerShape(16.dp)
                        )
                        .clickable(enabled = enabled) {
                            isOn = true
                            onPrankOn()
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (isOn) Neon else Dim)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "PRANK ON",
                        color = if (isOn) White else Muted,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.width(14.dp))

                // PRANK OFF
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(96.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (!isOn) OnBg else OffBg)
                        .border(
                            1.dp,
                            if (!isOn) Neon else OffBorder,
                            RoundedCornerShape(16.dp)
                        )
                        .clickable(enabled = enabled) {
                            isOn = false
                            onPrankOff()
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (!isOn) Neon else Dim)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "PRANK OFF",
                        color = if (!isOn) White else Muted,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(InputBg)
                    .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                if (message.isEmpty()) {
                    Text(
                        text = "Type a message...",
                        color = Dim,
                        fontSize = 15.sp
                    )
                }
                BasicTextField(
                    value = message,
                    onValueChange = { message = it },
                    textStyle = TextStyle(color = White, fontSize = 15.sp),
                    cursorBrush = SolidColor(Neon),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(if (enabled) Neon else Dim)
                .clickable(enabled = enabled) { onSend(message) },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "SEND TO VICTIM",
                color = Color(0xFF041206),
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )
        }

        Spacer(Modifier.height(18.dp))

        Text(
            text = "Status: $status",
            color = Muted,
            fontSize = 14.sp
        )
    }
}

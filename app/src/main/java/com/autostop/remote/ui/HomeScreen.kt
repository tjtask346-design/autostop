package com.autostop.remote.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay

val Bg = Color(0xFF000000)
val Green = Color(0xFF39FF8C)
val Dim = Color(0xFF5A9E78)
val CardBg = Color(0xFF050A07)
val Mono = FontFamily.Monospace

@Composable
fun HomeScreen(
    onSameNetClick: () -> Unit = {},
    onSecondCardClick: () -> Unit = {}
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Bg)
            .padding(horizontal = 22.dp)
            .padding(top = 48.dp)
    ) {
        // terminal line, type হয়ে উঠবে
        var typed by remember { mutableStateOf("") }
        LaunchedEffect(Unit) {
            "./start".forEach { typed += it; delay(90) }
        }
        Row {
            Text(
                "root@autostop:~$ ",
                color = Dim,
                fontFamily = Mono,
                fontSize = 15.sp
            )
            Text(
                typed,
                color = Green,
                fontFamily = Mono,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(36.dp))
        Logo(
            Modifier
                .size(190.dp)
                .align(Alignment.CenterHorizontally)
        )
        Spacer(Modifier.height(28.dp))

        // AutoStop_ blink করা cursor সহ
        var cursor by remember { mutableStateOf(true) }
        LaunchedEffect(Unit) {
            while (true) {
                delay(530)
                cursor = !cursor
            }
        }
        Text(
            "AutoStop" + if (cursor) "_" else " ",
            color = Color.White,
            fontFamily = Mono,
            fontSize = 44.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "SAME_WIFI  //  NO_ACCOUNT  //  NO_CLOUD",
            color = Dim,
            fontFamily = Mono,
            fontSize = 13.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(Modifier.height(44.dp))
        WindowCard(
            path = "~/samenet",
            icon = "⇄",
            title = "SameNet",
            subtitle = "একই WiFi তে অন্য ফোন control করো",
            onClick = onSameNetClick
        )
        Spacer(Modifier.height(18.dp))
        WindowCard(
            path = "~/battery",
            icon = "⚡",
            title = "Battery Guard",
            subtitle = "Charge পূর্ণ হইলে auto stop",
            onClick = onSecondCardClick
        )
    }
}

@Composable
fun Logo(modifier: Modifier = Modifier) {
    // বাইরের arc ধীরে ঘুরবে
    val rot by rememberInfiniteTransition(label = "")
        .animateFloat(
            0f,
            360f,
            infiniteRepeatable(tween(40000, easing = LinearEasing)),
            label = ""
        )

    Canvas(modifier) {
        val c = center
        val r = size.minDimension / 2 - 14.dp.toPx()
        val stroke = Stroke(7.dp.toPx(), cap = StrokeCap.Round)

        // ভাঙা বৃত্ত: ৩টা arc, ফাঁক রেখে
        listOf(-60f, 60f, 180f).forEach { start ->
            drawArc(
                Green,
                start + rot,
                80f,
                false,
                topLeft = Offset(c.x - r, c.y - r),
                size = Size(r * 2, r * 2),
                style = stroke
            )
        }
        // ভিতরের পাতলা বৃত্ত
        drawCircle(
            Green.copy(alpha = .35f),
            r * .78f,
            c,
            style = Stroke(2.dp.toPx())
        )

        // remote
        val rw = 52.dp.toPx()
        val rh = 96.dp.toPx()
        drawRoundRect(
            Color(0xFF0A140E),
            topLeft = Offset(c.x - rw / 2, c.y - rh / 2),
            size = Size(rw, rh),
            cornerRadius = CornerRadius(16.dp.toPx())
        )
        drawRoundRect(
            Green,
            topLeft = Offset(c.x - rw / 2, c.y - rh / 2),
            size = Size(rw, rh),
            cornerRadius = CornerRadius(16.dp.toPx()),
            style = Stroke(3.dp.toPx())
        )
        // remote এর বাটন
        drawCircle(
            Color(0xFFFF3B30),
            6.dp.toPx(),
            Offset(c.x, c.y - rh / 2 + 20.dp.toPx())
        )
        drawCircle(
            Green,
            11.dp.toPx(),
            c,
            style = Stroke(3.dp.toPx())
        )
        drawCircle(Green, 4.dp.toPx(), c)
        listOf(-13f, 0f, 13f).forEach { dx ->
            drawCircle(
                Dim,
                3.5.dp.toPx(),
                Offset(c.x + dx.dp.toPx(), c.y + rh / 2 - 20.dp.toPx())
            )
        }
    }
}

@Composable
fun WindowCard(
    path: String,
    icon: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit = {}
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CardBg)
            .border(1.dp, Green.copy(alpha = .45f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        // window header
        Row(
            Modifier
                .fillMaxWidth()
                .background(Color(0xFF08110B))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(
                Color(0xFFFF5F57),
                Color(0xFFFEBC2E),
                Color(0xFF28C840)
            ).forEach {
                Box(
                    Modifier
                        .size(11.dp)
                        .clip(CircleShape)
                        .background(it)
                )
                Spacer(Modifier.width(7.dp))
            }
            Spacer(Modifier.weight(1f))
            Text(
                path,
                color = Dim,
                fontFamily = Mono,
                fontSize = 13.sp
            )
        }
        // ভিতরের অংশ
        Row(
            Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Green.copy(alpha = .10f))
                    .border(1.dp, Green.copy(alpha = .5f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(icon, color = Green, fontSize = 26.sp)
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    color = Color.White,
                    fontFamily = Mono,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    subtitle,
                    color = Dim,
                    fontFamily = Mono,
                    fontSize = 13.sp
                )
            }
            Text(
                "[OK]",
                color = Green,
                fontFamily = Mono,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

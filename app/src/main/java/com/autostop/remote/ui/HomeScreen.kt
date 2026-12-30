package com.autostop.remote.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*

val Bg = Color(0xFF000000)
val Green = Color(0xFF2DFF7A)
val Gray = Color(0xFF9DB8A8)
val Mono = FontFamily.Monospace

@Composable
fun HomeScreen(onSameNet: () -> Unit = {}, onDifNet: () -> Unit = {}) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Bg)
            .padding(horizontal = 18.dp)
            .padding(top = 26.dp)
    ) {
        Row {
            Text(
                "root@autostop:~$  ",
                color = Green,
                fontFamily = Mono,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "./start",
                color = Color.White,
                fontFamily = Mono,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(10.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Green.copy(alpha = .5f))
        )

        Spacer(Modifier.height(34.dp))
        Logo(
            Modifier
                .size(300.dp)
                .align(Alignment.CenterHorizontally)
        )
        Spacer(Modifier.height(26.dp))

        Text(
            "AutoStop_",
            color = Green,
            fontSize = 52.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .shadow(18.dp, ambientColor = Green, spotColor = Green)
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "SELECT_CONNECTION_MODE",
            color = Gray,
            fontFamily = Mono,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(Modifier.height(34.dp))
        WindowCard(
            "~/samenet",
            "SameNet",
            "SAME_WIFI   //   NO_ACCOUNT",
            wifi = true,
            onSameNet
        )
        Spacer(Modifier.height(34.dp))
        WindowCard(
            "~/difnet",
            "DifNet",
            "CROSS_NETWORK   //   INTERNET",
            wifi = false,
            onDifNet
        )
    }
}

@Composable
fun Logo(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val c = center
        val r = size.minDimension / 2
        val thick = 34.dp.toPx()

        // glow: একই arc মোটা আর ঝাপসা আভা হিসেবে পিছনে
        fun arc(
            radius: Float,
            start: Float,
            sweep: Float,
            width: Float,
            color: Color
        ) {
            drawArc(
                color,
                start,
                sweep,
                false,
                topLeft = Offset(c.x - radius, c.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width, cap = StrokeCap.Butt)
            )
        }
        listOf(r - thick / 2 to -145f, r * .72f to -140f).forEach {
            arc(
                it.first,
                it.second,
                110f,
                thick + 26.dp.toPx(),
                Green.copy(alpha = .18f)
            )
            arc(it.first, it.second, 110f, thick, Green)
        }
        // নিচের বড় C আকৃতির arc
        arc(
            r - thick / 2,
            -28f,
            238f,
            thick + 26.dp.toPx(),
            Green.copy(alpha = .18f)
        )
        arc(r - thick / 2, -28f, 238f, thick, Green)

        // remote
        val rw = 74.dp.toPx()
        val rh = 158.dp.toPx()
        val tl = Offset(c.x - rw / 2, c.y - rh / 2 + 8.dp.toPx())
        drawRoundRect(
            Color.Black,
            tl,
            Size(rw, rh),
            CornerRadius(16.dp.toPx())
        )
        drawRoundRect(
            Green,
            tl,
            Size(rw, rh),
            CornerRadius(16.dp.toPx()),
            style = Stroke(3.dp.toPx())
        )
        // লাল বিন্দু
        drawCircle(
            Color(0xFFFF2B2B),
            8.dp.toPx(),
            Offset(c.x, tl.y + 26.dp.toPx())
        )
        // D-pad
        val dp = Offset(c.x, tl.y + 68.dp.toPx())
        drawCircle(
            Green,
            21.dp.toPx(),
            dp,
            style = Stroke(9.dp.toPx())
        )
        drawCircle(Green, 8.dp.toPx(), dp)
        // D-pad এর চারটা ত্রিভুজ
        listOf(0f to -1f, 0f to 1f, -1f to 0f, 1f to 0f)
            .forEach { (dx, dy) ->
                val p = Path().apply {
                    moveTo(
                        dp.x + dx * 30.dp.toPx(),
                        dp.y + dy * 30.dp.toPx()
                    )
                    lineTo(
                        dp.x + dy * 7.dp.toPx() + dx * 20.dp.toPx(),
                        dp.y + dx * 7.dp.toPx() + dy * 20.dp.toPx()
                    )
                    lineTo(
                        dp.x - dy * 7.dp.toPx() + dx * 20.dp.toPx(),
                        dp.y - dx * 7.dp.toPx() + dy * 20.dp.toPx()
                    )
                    close()
                }
                drawPath(p, Green)
            }
        // ৪টা pill বাটন
        listOf(-19f, 19f).forEach { dx ->
            listOf(112f, 134f).forEach { dy ->
                drawRoundRect(
                    Green,
                    Offset(
                        c.x + dx.dp.toPx() - 11.dp.toPx(),
                        tl.y + dy.dp.toPx()
                    ),
                    Size(22.dp.toPx(), 13.dp.toPx()),
                    CornerRadius(7.dp.toPx())
                )
            }
        }
    }
}

@Composable
fun WindowCard(
    path: String,
    title: String,
    subtitle: String,
    wifi: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF0B2417),
                        Color(0xFF03130A),
                        Color(0xFF0A2013)
                    )
                )
            )
            .border(1.5.dp, Green.copy(alpha = .8f), shape)
            .clickable { onClick() }
    ) {
        // header
        Row(
            Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF14301F),
                            Color(0xFF06170D)
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(
                Color(0xFFFF3B30),
                Color(0xFFFFB300),
                Color(0xFF2DFF7A)
            ).forEach {
                Box(
                    Modifier
                        .size(15.dp)
                        .clip(CircleShape)
                        .background(it)
                )
                Spacer(Modifier.width(11.dp))
            }
            Spacer(Modifier.weight(1f))
            Text(
                path,
                color = Gray,
                fontFamily = Mono,
                fontSize = 15.sp
            )
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Green.copy(alpha = .6f))
        )

        // ভিতর, কাচের তির্যক ঝলক সহ
        Box {
            Canvas(Modifier.matchParentSize()) {
                val p = Path().apply {
                    moveTo(size.width * .30f, 0f)
                    lineTo(size.width * .72f, 0f)
                    lineTo(size.width * .42f, size.height)
                    lineTo(0f, size.height)
                    lineTo(0f, size.height * .72f)
                    close()
                }
                drawPath(p, Color.White.copy(alpha = .055f))
                val p2 = Path().apply {
                    moveTo(size.width * .78f, 0f)
                    lineTo(size.width * .88f, 0f)
                    lineTo(size.width * .58f, size.height)
                    lineTo(size.width * .48f, size.height)
                    close()
                }
                drawPath(p2, Color.White.copy(alpha = .04f))
            }
            Row(
                Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF062B16))
                        .border(
                            1.5.dp,
                            Green.copy(alpha = .8f),
                            RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) { if (wifi) WifiIcon() else GlobeIcon() }

                Spacer(Modifier.width(20.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        title,
                        color = Green,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        subtitle,
                        color = Gray,
                        fontFamily = Mono,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    "[OK]",
                    color = Green,
                    fontFamily = Mono,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun WifiIcon() {
    Canvas(Modifier.size(52.dp)) {
        val c = Offset(center.x, size.height * .82f)
        listOf(.95f, .68f, .42f).forEach { f ->
            val r = size.minDimension * f / 1.4f
            drawArc(
                Green,
                -140f,
                100f,
                false,
                topLeft = Offset(c.x - r, c.y - r),
                size = Size(r * 2, r * 2),
                style = Stroke(6.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        drawCircle(Green, 6.dp.toPx(), c)
    }
}

@Composable
fun GlobeIcon() {
    Canvas(Modifier.size(56.dp)) {
        val r = size.minDimension / 2 - 3.dp.toPx()
        val s = Stroke(3.5.dp.toPx())
        drawCircle(Green, r, center, style = s)
        drawOval(
            Green,
            topLeft = Offset(center.x - r * .45f, center.y - r),
            size = Size(r * .9f, r * 2),
            style = s
        )
        drawLine(
            Green,
            Offset(center.x - r, center.y),
            Offset(center.x + r, center.y),
            3.5.dp.toPx()
        )
    }
}

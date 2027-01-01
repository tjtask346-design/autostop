package com.autostop.remote

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

private val Neon = Color(0xFF00F58A)
private val NeonSoft = Color(0xFF37EBA0)
private val Dark = Color(0xFF001009)
private val TextWhite = Color(0xFFF4FFF9)
private val Muted = Color(0xFF9BAFA7)

@Composable
fun AutoStopHomeScreen(
    onSameNetClick: () -> Unit = {},
    onDifNetClick: () -> Unit = {},
    @DrawableRes logoResId: Int? = R.drawable.home_logo
) {
    val infinite = rememberInfiniteTransition(label = "pulse")
    val pulse by infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "underscorePulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Dark)
    ) {
        BackgroundDesign()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))

            if (logoResId != null) {
                Box(
                    modifier = Modifier
                        .size(210.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF042015))
                        .border(1.5.dp, Neon.copy(alpha = 0.55f), CircleShape)
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = logoResId),
                        contentDescription = "AutoStop Logo",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }
            } else {
                RemoteLogo(modifier = Modifier.size(230.dp))
            }

            Spacer(Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Auto", color = TextWhite, fontSize = 44.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false)
                Text("Stop", color = Neon, fontSize = 44.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false)
                Text("_", color = Neon.copy(alpha = pulse), fontSize = 44.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false)
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(Modifier.weight(1f).height(1.dp).background(Neon.copy(alpha = 0.7f)))
                Text(
                    text = "Smart Connection Control",
                    color = Muted,
                    fontSize = 13.sp,
                    letterSpacing = 1.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                Box(Modifier.weight(1f).height(1.dp).background(Neon.copy(alpha = 0.7f)))
            }

            Spacer(Modifier.height(34.dp))

            ConnectionCard("SameNet", "SAME_WIFI  //  NO_ACCESS", true, onSameNetClick)
            Spacer(Modifier.height(20.dp))
            ConnectionCard("DifNet", "CROSS_NETWORK  //  INTERNET", false, onDifNetClick)
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun RemoteLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = size.minDimension * 0.34f
        drawCircle(Neon.copy(alpha = 0.12f), radius * 1.75f, center, style = Stroke(2.dp.toPx()))
        drawCircle(Neon.copy(alpha = 0.22f), radius * 1.55f, center, style = Stroke(2.dp.toPx()))
        drawCircle(Neon.copy(alpha = 0.8f), radius * 1.5f, center, style = Stroke(2.dp.toPx()))
        listOf(30f, 150f, 270f).forEach { angle ->
            val rad = Math.toRadians(angle.toDouble())
            drawCircle(
                NeonSoft,
                5.dp.toPx(),
                Offset(center.x + (radius * 1.5f * cos(rad)).toFloat(), center.y + (radius * 1.5f * sin(rad)).toFloat())
            )
        }
        drawArc(
            Brush.linearGradient(listOf(Neon, NeonSoft)),
            135f, 270f, false,
            Offset(center.x - radius, center.y - radius), Size(radius * 2, radius * 2),
            style = Stroke(17.dp.toPx(), cap = StrokeCap.Butt)
        )
        listOf(Triple(205f, 130f, 0.94f), Triple(215f, 110f, 0.76f)).forEach { (start, sweep, scale) ->
            val r = radius * scale
            drawArc(Neon, start, sweep, false, Offset(center.x - r, center.y - r), Size(r * 2, r * 2), style = Stroke(13.dp.toPx(), cap = StrokeCap.Butt))
        }
        val remoteWidth = 37.dp.toPx()
        val remoteHeight = 91.dp.toPx()
        val remoteTop = center.y - remoteHeight / 2
        drawRoundRect(Neon, Offset(center.x - remoteWidth / 2, remoteTop), Size(remoteWidth, remoteHeight), CornerRadius(7.dp.toPx()), style = Stroke(2.dp.toPx()))
        drawCircle(Color.Red, 4.dp.toPx(), Offset(center.x, remoteTop + 12.dp.toPx()))
        drawCircle(Neon, 10.dp.toPx(), Offset(center.x, center.y - 2.dp.toPx()), style = Stroke(3.dp.toPx()))
        drawCircle(Neon, 3.dp.toPx(), Offset(center.x, center.y - 2.dp.toPx()))
        listOf(-6f, 6f).forEach { dx ->
            listOf(22f, 34f).forEach { dy ->
                drawCircle(Neon, 3.dp.toPx(), Offset(center.x + dx.dp.toPx(), remoteTop + dy.dp.toPx() + 39.dp.toPx()))
            }
        }
    }
}

@Composable
private fun ConnectionCard(title: String, description: String, isWifi: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(30.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 124.dp)
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFF075638), Color(0xFF05291D), Color(0xFF00150D))))
            .border(1.5.dp, Brush.linearGradient(listOf(Neon, Color(0xFF087A4B), Color(0xFF03442C))), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(17.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(82.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF001B11))
                .border(1.5.dp, Neon.copy(alpha = 0.7f), RoundedCornerShape(22.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (isWifi) WifiIcon(Modifier.size(53.dp)) else GlobeIcon(Modifier.size(53.dp))
            Box(
                modifier = Modifier.align(Alignment.BottomEnd).size(23.dp).clip(CircleShape).background(Neon),
                contentAlignment = Alignment.Center
            ) {
                Text("✓", color = Dark, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
        Spacer(Modifier.width(18.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
            Text(title, color = TextWhite, fontSize = 23.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(10.dp))
            Text(description, color = Muted, fontSize = 11.sp, letterSpacing = 0.2.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(9.dp).clip(CircleShape).background(Neon))
                Spacer(Modifier.width(8.dp))
                Text("Active", color = Neon, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF003421)).border(1.dp, Neon.copy(alpha = 0.45f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("›", color = Neon, fontSize = 34.sp, modifier = Modifier.offset(y = (-3).dp))
        }
    }
}

@Composable
private fun WifiIcon(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        listOf(0.95f, 0.68f, 0.4f).forEach { scale ->
            val w = size.width * scale
            val h = size.height * scale
            drawArc(Neon, 220f, 100f, false, Offset(centerX - w / 2, centerY - h / 2), Size(w, h), style = Stroke(4.dp.toPx(), cap = StrokeCap.Round))
        }
        drawCircle(Neon, 4.dp.toPx(), Offset(centerX, centerY + 17.dp.toPx()))
    }
}

@Composable
private fun GlobeIcon(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = size.minDimension * 0.44f
        drawCircle(Neon, radius, style = Stroke(2.5.dp.toPx()))
        drawOval(Neon, Offset(center.x - radius * 0.48f, center.y - radius), Size(radius * 0.96f, radius * 2), style = Stroke(2.dp.toPx()))
        drawLine(Neon, Offset(center.x - radius, center.y), Offset(center.x + radius, center.y), strokeWidth = 2.dp.toPx())
        drawArc(Neon, 0f, 180f, false, Offset(center.x - radius, center.y - radius * 0.5f), Size(radius * 2, radius), style = Stroke(1.8.dp.toPx()))
        drawArc(Neon, 180f, 180f, false, Offset(center.x - radius, center.y), Size(radius * 2, radius), style = Stroke(1.8.dp.toPx()))
    }
}

@Composable
private fun BackgroundDesign() {
    Canvas(Modifier.fillMaxSize()) {
        val topWave = Path().apply {
            moveTo(0f, 0f); lineTo(size.width * 0.42f, 0f)
            cubicTo(size.width * 0.28f, size.height * 0.12f, size.width * 0.15f, size.height * 0.12f, 0f, size.height * 0.15f)
            close()
        }
        drawPath(topWave, Brush.linearGradient(listOf(Color(0xFF00B96C), Color(0xFF002719), Dark)))

        val bottomWave = Path().apply {
            moveTo(0f, size.height * 0.92f)
            cubicTo(size.width * 0.25f, size.height * 0.96f, size.width * 0.55f, size.height * 0.87f, size.width, size.height * 0.90f)
            lineTo(size.width, size.height); lineTo(0f, size.height); close()
        }
        drawPath(bottomWave, Brush.verticalGradient(listOf(Color(0xFF003C25), Color(0xFF00A85E), Color(0xFF00351F))))

        val waveLine = Path().apply {
            moveTo(0f, size.height * 0.92f)
            cubicTo(size.width * 0.25f, size.height * 0.96f, size.width * 0.55f, size.height * 0.87f, size.width, size.height * 0.90f)
        }
        drawPath(waveLine, Neon.copy(alpha = 0.5f), style = Stroke(1.5.dp.toPx()))

        for (x in 0..5) for (y in 0..9) {
            drawCircle(Neon.copy(alpha = 0.12f), 1.5.dp.toPx(), Offset(size.width - (x * 15.dp.toPx()), y * 15.dp.toPx() + 20.dp.toPx()))
        }
        for (x in 0..6) for (y in 0..7) {
            drawCircle(Neon.copy(alpha = 0.2f), 1.5.dp.toPx(), Offset(x * 13.dp.toPx(), size.height * 0.85f + y * 13.dp.toPx()))
        }
    }
}

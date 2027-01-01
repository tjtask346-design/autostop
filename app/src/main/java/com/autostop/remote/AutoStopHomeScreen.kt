package com.autostop.remote

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import kotlin.math.min

private val Black = Color(0xFF000500)
private val Neon = Color(0xFF00F477)
private val NeonLight = Color(0xFF32FF91)
private val Muted = Color(0xFFA5B9AA)
private val CardDark = Color(0xFF00190C)

@Composable
fun AutoStopHomeScreen(
    onSameNetClick: () -> Unit = {},
    onDifNetClick: () -> Unit = {}
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Black)
    ) {
        val w = maxWidth
        val h = maxHeight

        val horizontal = w * 0.052f
        val titleSize = (w.value * 0.067f).coerceIn(23f, 42f).sp
        val cardHeight = min(w * 0.31f, h * 0.145f)
        val iconSize = min(w * 0.145f, cardHeight * 0.53f)

        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF00351B).copy(alpha = 0.24f),
                        Color.Transparent
                    ),
                    center = Offset(size.width / 2, size.height * 0.30f),
                    radius = size.width * 0.8f
                ),
                radius = size.width * 0.8f,
                center = Offset(size.width / 2, size.height * 0.30f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = horizontal),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(h * 0.075f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(h * 0.035f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "root@autostop:~$",
                    color = Neon,
                    fontSize = (w.value * 0.037f).coerceIn(13f, 25f).sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1
                )

                Spacer(Modifier.width(w * 0.025f))

                Text(
                    "./start",
                    color = Color(0xFFE7F1E9),
                    fontSize = (w.value * 0.037f).coerceIn(13f, 25f).sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(Modifier.height(h * 0.008f))

            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Neon.copy(alpha = 0.75f),
                                Neon.copy(alpha = 0.08f)
                            )
                        )
                    )
            )

            Spacer(Modifier.height(h * 0.045f))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(h * 0.27f),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.home_logo),
                    contentDescription = "AutoStop Logo",
                    modifier = Modifier
                        .fillMaxHeight()
                        .widthIn(max = w * 0.76f),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(Modifier.height(h * 0.018f))

            val infinite = rememberInfiniteTransition(label = "AutoStopTitle")
            val underscoreAlpha by infinite.animateFloat(
                initialValue = 0.15f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 850, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "underscorePulse"
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "AutoStop",
                    color = Neon,
                    fontSize = titleSize,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.8).sp
                )
                Text(
                    text = "_",
                    color = Neon.copy(alpha = underscoreAlpha),
                    fontSize = titleSize,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(Modifier.height(h * 0.017f))

            Text(
                text = "SELECT_CONNECTION_MODE",
                color = Muted,
                fontSize = (w.value * 0.029f).coerceIn(10f, 16f).sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.5.sp,
                maxLines = 1
            )

            Spacer(Modifier.height(h * 0.052f))

            TerminalCard(
                title = "SameNet",
                directory = "~/samenet",
                description = "SAME_WIFI  //  NO_ACCOUNT",
                icon = TerminalIcon.WIFI,
                height = cardHeight,
                iconSize = iconSize,
                titleSize = (w.value * 0.044f).coerceIn(17f, 27f).sp,
                descriptionSize = (w.value * 0.020f).coerceIn(8f, 12f).sp,
                onClick = onSameNetClick
            )

            Spacer(Modifier.height(h * 0.030f))

            TerminalCard(
                title = "DifNet",
                directory = "~/difnet",
                description = "CROSS_NETWORK  //  INTERNET",
                icon = TerminalIcon.GLOBE,
                height = cardHeight,
                iconSize = iconSize,
                titleSize = (w.value * 0.044f).coerceIn(17f, 27f).sp,
                descriptionSize = (w.value * 0.020f).coerceIn(8f, 12f).sp,
                onClick = onDifNetClick
            )

            Spacer(Modifier.weight(1f))
        }
    }
}

private enum class TerminalIcon {
    WIFI, GLOBE
}

@Composable
private fun TerminalCard(
    title: String,
    directory: String,
    description: String,
    icon: TerminalIcon,
    height: Dp,
    iconSize: Dp,
    titleSize: TextUnit,
    descriptionSize: TextUnit,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF07351F),
                        CardDark,
                        Color(0xFF001006)
                    )
                )
            )
            .drawBehind {
                val shine = Path().apply {
                    moveTo(size.width * 0.29f, 0f)
                    lineTo(size.width * 0.57f, 0f)
                    lineTo(size.width * 0.32f, size.height)
                    lineTo(size.width * 0.05f, size.height)
                    close()
                }
                drawPath(
                    shine,
                    Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.09f),
                            Color.White.copy(alpha = 0.025f),
                            Color.Transparent
                        )
                    )
                )

                val shine2 = Path().apply {
                    moveTo(size.width * 0.64f, 0f)
                    lineTo(size.width * 0.72f, 0f)
                    lineTo(size.width * 0.47f, size.height)
                    lineTo(size.width * 0.39f, size.height)
                    close()
                }
                drawPath(shine2, Color.White.copy(alpha = 0.035f))

                drawRect(
                    Brush.horizontalGradient(
                        listOf(Neon.copy(alpha = 0.08f), Color.Transparent)
                    )
                )
            }
            .border(
                1.3.dp,
                Brush.linearGradient(
                    listOf(Neon, Color(0xFF078D4C), Neon.copy(alpha = 0.85f))
                ),
                shape
            )
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.34f)
                .padding(horizontal = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TerminalDot(Color(0xFFFF4545))
            Spacer(Modifier.width(9.dp))
            TerminalDot(Color(0xFFFFC928))
            Spacer(Modifier.width(9.dp))
            TerminalDot(Color(0xFF28F48A))
            Spacer(Modifier.weight(1f))
            Text(
                directory,
                color = Muted,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                maxLines = 1
            )
        }

        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Neon.copy(alpha = 0.30f))
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 13.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(iconSize)
                    .clip(RoundedCornerShape(11.dp))
                    .background(Color(0xFF06331F))
                    .border(1.3.dp, Neon.copy(alpha = 0.75f), RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center
            ) {
                when (icon) {
                    TerminalIcon.WIFI -> WifiArtwork(Modifier.fillMaxSize(0.78f))
                    TerminalIcon.GLOBE -> GlobeArtwork(Modifier.fillMaxSize(0.78f))
                }
            }

            Spacer(Modifier.width(13.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    title,
                    color = Neon,
                    fontSize = titleSize,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    description,
                    color = Muted,
                    fontSize = descriptionSize,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(5.dp))

            Text(
                "[OK]",
                color = Neon,
                fontSize = (titleSize.value * 0.82f).sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Spacer(Modifier.width(5.dp))
        }
    }
}

@Composable
private fun TerminalDot(color: Color) {
    Box(
        Modifier
            .size(10.dp)
            .clip(RoundedCornerShape(50))
            .background(color)
    )
}

@Composable
private fun WifiArtwork(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val cx = size.width / 2
        val cy = size.height / 2

        listOf(0.94f, 0.65f, 0.36f).forEach { factor ->
            val width = size.width * factor
            val height = size.height * factor

            drawArc(
                color = Neon,
                startAngle = 220f,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = Offset(cx - width / 2, cy - height / 2),
                size = Size(width, height),
                style = Stroke(width = size.width * 0.065f, cap = StrokeCap.Round)
            )
        }

        drawCircle(
            color = Neon,
            radius = size.width * 0.055f,
            center = Offset(cx, cy + size.height * 0.31f)
        )
    }
}

@Composable
private fun GlobeArtwork(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val center = Offset(size.width / 2, size.height / 2)
        val r = size.minDimension * 0.46f

        drawCircle(color = Neon, radius = r, center = center, style = Stroke(size.width * 0.045f))
        drawOval(
            color = Neon,
            topLeft = Offset(center.x - r * 0.46f, center.y - r),
            size = Size(r * 0.92f, r * 2),
            style = Stroke(size.width * 0.04f)
        )
        drawLine(
            Neon,
            Offset(center.x - r, center.y),
            Offset(center.x + r, center.y),
            strokeWidth = size.width * 0.04f
        )
        drawArc(
            Neon, 180f, 180f, false,
            Offset(center.x - r, center.y - r * 0.48f), Size(r * 2, r * 0.96f),
            style = Stroke(size.width * 0.04f)
        )
        drawArc(
            Neon, 0f, 180f, false,
            Offset(center.x - r, center.y - r * 0.48f), Size(r * 2, r * 0.96f),
            style = Stroke(size.width * 0.04f)
        )
    }
}

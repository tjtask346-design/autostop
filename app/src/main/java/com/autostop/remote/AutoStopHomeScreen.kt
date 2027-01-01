
package com.autostop.remote

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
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
private val Neon = Color(0xFF25F56B)
private val NeonLight = Color(0xFF32FF91)
private val Muted = Color(0xFFA5B9AA)
private val CardDark = Color(0xFF001609)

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

        val titleSize =
            (w.value * 0.067f).coerceIn(23f, 42f).sp

        val cardHeight = min(w * 0.31f, h * 0.145f)

        val iconSize = min(w * 0.145f, cardHeight * 0.53f)

        // Background atmosphere
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Black)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF00351B).copy(alpha = 0.20f),
                        Color.Transparent
                    ),
                    center = Offset(
                        size.width / 2f,
                        size.height * 0.32f
                    ),
                    radius = size.width * 0.78f
                ),
                radius = size.width * 0.78f,
                center = Offset(
                    size.width / 2f,
                    size.height * 0.32f
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = horizontal),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // ==================================
            // TERMINAL HEADER
            // ==================================

            Spacer(Modifier.height(h * 0.035f))

            Row(
                modifier = Modifier
                    .offset(x = -w * 0.015f)
                    .requiredWidth(w * 0.92f)
                    .height(h * 0.035f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "root@autostop:~$",
                    color = Neon,
                    fontSize = (w.value * 0.037f)
                        .coerceIn(13f, 25f).sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    softWrap = false
                )

                Spacer(Modifier.width(w * 0.025f))

                Text(
                    text = "./start",
                    color = Color(0xFFE7F1E9),
                    fontSize = (w.value * 0.037f)
                        .coerceIn(13f, 25f).sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1
                )
            }

            Spacer(Modifier.height(h * 0.008f))

            // Terminal underline
            Box(
                modifier = Modifier
                    .offset(x = -w * 0.015f)
                    .requiredWidth(w * 0.92f)
                    .height(1.5.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xFF20E879),
                                Color(0xFF087D42),
                                Color(0xFF06351E)
                            )
                        )
                    )
            )

            // ==================================
            // LOGO
            // ==================================

            Spacer(Modifier.height(h * 0.045f))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(h * 0.27f),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(
                        id = R.drawable.home_logo
                    ),
                    contentDescription = "AutoStop Logo",
                    modifier = Modifier
                        .fillMaxHeight()
                        .widthIn(max = w * 0.76f),
                    contentScale = ContentScale.Fit
                )
            }

            // ==================================
            // TITLE
            // ==================================

            Spacer(Modifier.height(h * 0.012f))

            val infinite = rememberInfiniteTransition(
                label = "AutoStopTitle"
            )

            val underscoreAlpha by infinite.animateFloat(
                initialValue = 0.15f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 850,
                        easing = LinearEasing
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "underscorePulse"
            )

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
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
                fontSize = (w.value * 0.029f)
                    .coerceIn(10f, 16f).sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.5.sp,
                maxLines = 1
            )

            // ==================================
            // CONNECTION CARDS
            // ==================================

            Spacer(Modifier.height(h * 0.052f))

            TerminalCard(
                title = "SameNet",
                directory = "~/samenet",
                description = "SAME_WIFI  //  NO_ACCOUNT",
                icon = TerminalIcon.WIFI,
                height = cardHeight,
                iconSize = iconSize,
                titleSize = (w.value * 0.044f)
                    .coerceIn(17f, 27f).sp,
                descriptionSize = (w.value * 0.020f)
                    .coerceIn(8f, 12f).sp,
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
                titleSize = (w.value * 0.044f)
                    .coerceIn(17f, 27f).sp,
                descriptionSize = (w.value * 0.020f)
                    .coerceIn(8f, 12f).sp,
                onClick = onDifNetClick
            )

            Spacer(Modifier.weight(1f))
        }
    }
}

// ======================================
// TERMINAL CARD
// ======================================

private enum class TerminalIcon {
    WIFI,
    GLOBE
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
    val shape = RoundedCornerShape(20.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .shadow(
                elevation = 16.dp,
                shape = shape,
                ambientColor = Neon.copy(alpha = 0.28f),
                spotColor = Neon.copy(alpha = 0.38f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF103B24),
                        Color(0xFF062516),
                        Color(0xFF001609),
                        Color(0xFF001006)
                    )
                )
            )
            .drawBehind {

                val w = size.width
                val h = size.height

                // Top reflection
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.12f),
                            Color(0xFF3AFF91).copy(alpha = 0.045f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = h * 0.55f
                    )
                )

                // Main diagonal reflection
                val mainShine = Path().apply {
                    moveTo(w * 0.30f, 0f)
                    lineTo(w * 0.58f, 0f)
                    lineTo(w * 0.31f, h)
                    lineTo(w * 0.03f, h)
                    close()
                }

                drawPath(
                    path = mainShine,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.13f),
                            Color(0xFF9AFFBA).copy(alpha = 0.075f),
                            Color.Transparent
                        ),
                        start = Offset(w * 0.25f, 0f),
                        end = Offset(w * 0.35f, h)
                    )
                )

                // Secondary reflection
                val secondShine = Path().apply {
                    moveTo(w * 0.63f, 0f)
                    lineTo(w * 0.73f, 0f)
                    lineTo(w * 0.46f, h)
                    lineTo(w * 0.36f, h)
                    close()
                }

                drawPath(
                    path = secondShine,
                    color = Color.White.copy(alpha = 0.045f)
                )

                // Bottom green reflection
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFF00FF70).copy(alpha = 0.055f)
                        ),
                        startY = h * 0.65f,
                        endY = h
                    )
                )
            }
            .border(
                width = 1.6.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF45FF91),
                        Color(0xFF0CBF69),
                        Color(0xFF24F77B),
                        Color(0xFF079C52)
                    )
                ),
                shape = shape
            )
            .clickable(onClick = onClick)
    ) {

        // ==================================
        // CARD HEADER
        // ==================================

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.34f)
                .padding(horizontal = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            TerminalDot(Color(0xFFFF4545))

            Spacer(Modifier.width(9.dp))

            TerminalDot(Color(0xFFFFC928))

            Spacer(Modifier.width(9.dp))

            TerminalDot(Color(0xFF28F48A))

            Spacer(Modifier.weight(1f))

            Text(
                text = directory,
                color = Muted,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                softWrap = false
            )
        }

        // Header divider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Color(0xFF20E879).copy(alpha = 0.38f)
                )
        )

        // ==================================
        // CARD CONTENT
        // ==================================

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(
                    horizontal = 13.dp,
                    vertical = 7.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Icon glass container
            Box(
                modifier = Modifier
                    .size(iconSize)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF105A35),
                                Color(0xFF06331F),
                                Color(0xFF032316)
                            )
                        )
                    )
                    .border(
                        1.5.dp,
                        Color(0xFF1AD875).copy(alpha = 0.85f),
                        RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {

                when (icon) {

                    TerminalIcon.WIFI -> {
                        WifiArtwork(
                            Modifier.size(40.dp)
                        )
                    }

                    TerminalIcon.GLOBE -> {
                        GlobeArtwork(
                            Modifier.fillMaxSize(0.78f)
                        )
                    }
                }
            }

            Spacer(Modifier.width(13.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {

                Text(
                    text = title,
                    color = NeonLight,
                    fontSize = titleSize,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    text = description,
                    color = Muted,
                    fontSize = descriptionSize,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(5.dp))

            Text(
                text = "[OK]",
                color = NeonLight,
                fontSize = (titleSize.value * 0.82f).sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false
            )

            Spacer(Modifier.width(5.dp))
        }
    }
}

// ======================================
// TERMINAL DOTS
// ======================================

@Composable
private fun TerminalDot(color: Color) {
    Box(
        modifier = Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(color)
    )
}

// ======================================
// WIFI ICON
// ======================================

@Composable
private fun WifiArtwork(
    modifier: Modifier = Modifier
) {
    Canvas(modifier) {

        val cx = size.width / 2f
        val cy = size.height * 0.72f

        val strokeWidth = size.width * 0.085f

        val radii = listOf(
            size.width * 0.45f,
            size.width * 0.31f,
            size.width * 0.17f
        )

        radii.forEach { radius ->

            drawArc(
                color = Neon,
                startAngle = 225f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset(
                    cx - radius,
                    cy - radius
                ),
                size = Size(
                    radius * 2f,
                    radius * 2f
                ),
                style = Stroke(
                    width = strokeWidth,
                    cap = StrokeCap.Round
                )
            )
        }

        // Centered dot
        drawCircle(
            color = Neon,
            radius = size.width * 0.065f,
            center = Offset(
                cx,
                size.height * 0.76f
            )
        )
    }
}

// ======================================
// GLOBE ICON
// ======================================

@Composable
private fun GlobeArtwork(
    modifier: Modifier = Modifier
) {
    Canvas(modifier) {

        val center = Offset(
            size.width / 2f,
            size.height / 2f
        )

        val r = size.minDimension * 0.46f

        val strokeWidth = size.width * 0.045f

        val stroke = Stroke(
            width = strokeWidth
        )

        // Outer circle
        drawCircle(
            color = Neon,
            radius = r,
            center = center,
            style = stroke
        )

        // Vertical meridian
        drawOval(
            color = Neon,
            topLeft = Offset(
                center.x - r * 0.43f,
                center.y - r
            ),
            size = Size(
                r * 0.86f,
                r * 2f
            ),
            style = stroke
        )

        // Equator
        drawLine(
            color = Neon,
            start = Offset(center.x - r, center.y),
            end = Offset(center.x + r, center.y),
            strokeWidth = strokeWidth
        )

        // Upper latitude
        val upper = Path().apply {
            moveTo(
                center.x - r * 0.83f,
                center.y - r * 0.48f
            )

            cubicTo(
                center.x - r * 0.2767f,
                center.y - r * 0.7267f,
                center.x + r * 0.2767f,
                center.y - r * 0.7267f,
                center.x + r * 0.83f,
                center.y - r * 0.48f
            )
        }

        drawPath(
            path = upper,
            color = Neon,
            style = stroke
        )

        // Lower latitude
        val lower = Path().apply {
            moveTo(
                center.x - r * 0.83f,
                center.y + r * 0.48f
            )

            cubicTo(
                center.x - r * 0.2767f,
                center.y + r * 0.7267f,
                center.x + r * 0.2767f,
                center.y + r * 0.7267f,
                center.x + r * 0.83f,
                center.y + r * 0.48f
            )
        }

        drawPath(
            path = lower,
            color = Neon,
            style = stroke
        )
    }
}

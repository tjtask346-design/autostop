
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

        val titleSize =
            (w.value * 0.082f).coerceIn(25f, 42f).sp

        val cardHeight = run {
            val byWidth = w * 0.31f
            val byHeight = h * 0.145f
            if (byWidth < byHeight) byWidth else byHeight
        }

        val iconSize = run {
            val byWidth = w * 0.145f
            val byHeight = cardHeight * 0.53f
            if (byWidth < byHeight) byWidth else byHeight
        }

        // Background glow
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF00351B).copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = Offset(
                        size.width / 2,
                        size.height * 0.32f
                    ),
                    radius = size.width * 0.8f
                ),
                radius = size.width * 0.8f,
                center = Offset(
                    size.width / 2,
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

            // TERMINAL HEADER
            Spacer(Modifier.height(h * 0.025f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(h * 0.035f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "root@autostop:~$",
                    color = Neon,
                    fontSize = (w.value * 0.039f)
                        .coerceIn(14f, 25f).sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    softWrap = false
                )

                Spacer(Modifier.width(w * 0.025f))

                Text(
                    text = "./start",
                    color = Color(0xFFE7F1E9),
                    fontSize = (w.value * 0.039f)
                        .coerceIn(14f, 25f).sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1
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
                                Neon.copy(alpha = 0.08f),
                                Color.Transparent
                            )
                        )
                    )
            )

            // LOGO
            Spacer(Modifier.height(h * 0.035f))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(h * 0.34f),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(
                        id = R.drawable.home_logo
                    ),
                    contentDescription = "AutoStop Logo",
                    modifier = Modifier
                        .fillMaxHeight()
                        .widthIn(max = w * 0.88f),
                    contentScale = ContentScale.Fit
                )
            }

            // TITLE WITH PULSING UNDERSCORE
            Spacer(Modifier.height(h * 0.008f))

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

            Spacer(Modifier.height(h * 0.016f))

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

            // CONNECTION CARDS
            Spacer(Modifier.height(h * 0.040f))

            TerminalCard(
                title = "SameNet",
                directory = "~/samenet",
                description = "SAME_WIFI  //  NO_ACCOUNT",
                icon = TerminalIcon.WIFI,
                height = cardHeight,
                iconSize = iconSize,
                titleSize = (w.value * 0.055f)
                    .coerceIn(19f, 30f).sp,
                descriptionSize = (w.value * 0.020f)
                    .coerceIn(8f, 12f).sp,
                onClick = onSameNetClick
            )

            Spacer(Modifier.height(h * 0.022f))

            TerminalCard(
                title = "DifNet",
                directory = "~/difnet",
                description = "CROSS_NETWORK  //  INTERNET",
                icon = TerminalIcon.GLOBE,
                height = cardHeight,
                iconSize = iconSize,
                titleSize = (w.value * 0.055f)
                    .coerceIn(19f, 30f).sp,
                descriptionSize = (w.value * 0.020f)
                    .coerceIn(8f, 12f).sp,
                onClick = onDifNetClick
            )

            Spacer(Modifier.weight(1f))
        }
    }
}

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
    val shape = RoundedCornerShape(16.dp)

    val headerHeight = height * 0.34f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = Neon.copy(alpha = 0.20f),
                spotColor = Neon.copy(alpha = 0.25f)
            )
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
                        colors = listOf(
                            Color.White.copy(alpha = 0.12f),
                            Color.White.copy(alpha = 0.035f),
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

                drawPath(
                    shine2,
                    Color.White.copy(alpha = 0.045f)
                )

                drawRect(
                    Brush.horizontalGradient(
                        listOf(
                            Neon.copy(alpha = 0.07f),
                            Color.Transparent
                        )
                    )
                )
            }
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Neon,
                        Color(0xFF078D4C),
                        Neon.copy(alpha = 0.85f)
                    )
                ),
                shape = shape
            )
            .clickable(onClick = onClick)
    ) {

        // CARD HEADER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(headerHeight)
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
                text = directory,
                color = Muted,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                softWrap = false
            )
        }

        // HEADER DIVIDER
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Neon.copy(alpha = 0.30f))
        )

        // CARD CONTENT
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

            // ICON BOX
            Box(
                modifier = Modifier
                    .size(iconSize)
                    .clip(RoundedCornerShape(11.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF09472A),
                                Color(0xFF06331F),
                                Color(0xFF021A0D)
                            )
                        )
                    )
                    .border(
                        1.4.dp,
                        Neon.copy(alpha = 0.75f),
                        RoundedCornerShape(11.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                when (icon) {
                    TerminalIcon.WIFI ->
                        WifiArtwork(
                            Modifier.fillMaxSize(0.78f)
                        )

                    TerminalIcon.GLOBE ->
                        GlobeArtwork(
                            Modifier.fillMaxSize(0.78f)
                        )
                }
            }

            Spacer(Modifier.width(13.dp))

            // TEXT
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    color = NeonLight,
                    fontSize = titleSize,
                    fontWeight = FontWeight.Bold,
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
                    overflow = TextOverflow.Ellipsis,
                    softWrap = false
                )
            }

            Spacer(Modifier.width(5.dp))

            // STATUS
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

@Composable
private fun TerminalDot(color: Color) {
    Box(
        Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(color)
    )
}

// WIFI: Three centered waves + one centered dot
@Composable
private fun WifiArtwork(
    modifier: Modifier = Modifier
) {
    Canvas(modifier) {

        val w = size.width
        val h = size.height
        val cx = w / 2f

        fun wifiWave(
            left: Float,
            right: Float,
            top: Float,
            bottom: Float,
            stroke: Float
        ) {
            val path = Path().apply {
                moveTo(w * left, h * bottom)

                cubicTo(
                    w * (left + 0.12f),
                    h * top,
                    w * (right - 0.12f),
                    h * top,
                    w * right,
                    h * bottom
                )
            }

            drawPath(
                path = path,
                color = Neon,
                style = Stroke(
                    width = stroke,
                    cap = StrokeCap.Round
                )
            )
        }

        wifiWave(
            left = 0.12f,
            right = 0.88f,
            top = 0.05f,
            bottom = 0.48f,
            stroke = w * 0.075f
        )

        wifiWave(
            left = 0.25f,
            right = 0.75f,
            top = 0.25f,
            bottom = 0.57f,
            stroke = w * 0.075f
        )

        wifiWave(
            left = 0.39f,
            right = 0.61f,
            top = 0.43f,
            bottom = 0.65f,
            stroke = w * 0.075f
        )

        // Dot exactly on the center axis
        drawCircle(
            color = Neon,
            radius = w * 0.065f,
            center = Offset(
                cx,
                h * 0.83f
            )
        )
    }
}

// GLOBE: Outer circle + vertical meridian + curved latitude
@Composable
private fun GlobeArtwork(
    modifier: Modifier = Modifier
) {
    Canvas(modifier) {

        val cx = size.width / 2f
        val cy = size.height / 2f

        val r = size.minDimension * 0.46f
        val stroke = size.width * 0.045f

        // Outer circle
        drawCircle(
            color = Neon,
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(stroke)
        )

        // Vertical meridian
        drawOval(
            color = Neon,
            topLeft = Offset(
                cx - r * 0.43f,
                cy - r
            ),
            size = Size(
                r * 0.86f,
                r * 2f
            ),
            style = Stroke(stroke)
        )

        // Equator
        drawLine(
            color = Neon,
            start = Offset(cx - r, cy),
            end = Offset(cx + r, cy),
            strokeWidth = stroke
        )

        // Upper latitude
        val upper = Path().apply {
            moveTo(cx - r * 0.87f, cy - r * 0.48f)

            cubicTo(
                cx - r * 0.35f,
                cy - r * 0.70f,
                cx + r * 0.35f,
                cy - r * 0.70f,
                cx + r * 0.87f,
                cy - r * 0.48f
            )
        }

        drawPath(
            upper,
            color = Neon,
            style = Stroke(stroke)
        )

        // Lower latitude
        val lower = Path().apply {
            moveTo(cx - r * 0.87f, cy + r * 0.48f)

            cubicTo(
                cx - r * 0.35f,
                cy + r * 0.70f,
                cx + r * 0.35f,
                cy + r * 0.70f,
                cx + r * 0.87f,
                cy + r * 0.48f
            )
        }

        drawPath(
            lower,
            color = Neon,
            style = Stroke(stroke)
        )
    }
}

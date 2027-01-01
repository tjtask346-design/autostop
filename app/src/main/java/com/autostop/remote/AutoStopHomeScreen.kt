
package com.autostop.remote

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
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

        val logoHeight = min(
            w * 0.76f,
            h * 0.275f
        )

        val cardHeight = min(
            w * 0.31f,
            h * 0.145f
        ).coerceAtLeast(105.dp)

        val iconSize = min(
            w * 0.145f,
            cardHeight * 0.55f
        )

        val titleSize =
            (w.value * 0.067f).coerceIn(23f, 42f).sp

        val cardTitleSize =
            (w.value * 0.044f).coerceIn(17f, 27f).sp

        val descriptionSize =
            (w.value * 0.020f).coerceIn(8f, 12f).sp

        // Background glow

        Canvas(Modifier.fillMaxSize()) {

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF00351B).copy(alpha = 0.28f),
                        Color.Transparent
                    ),
                    center = Offset(
                        size.width / 2,
                        size.height * 0.32f
                    ),
                    radius = size.width * 0.75f
                ),
                radius = size.width * 0.75f,
                center = Offset(
                    size.width / 2,
                    size.height * 0.32f
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = horizontal),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // =====================================
            // TERMINAL HEADER
            // =====================================

            Spacer(Modifier.height(h * 0.075f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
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

            // =====================================
            // LOGO
            // =====================================

            Spacer(Modifier.height(h * 0.045f))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(logoHeight),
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

            // =====================================
            // AUTOSTOP TITLE ANIMATION
            // =====================================

            Spacer(Modifier.height(h * 0.018f))

            val infinite = rememberInfiniteTransition(
                label = "AutoStopTitle"
            )

            val underscoreAlpha by infinite.animateFloat(
                initialValue = 0.18f,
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
                    letterSpacing = (-0.8).sp,
                    style = TextStyle(
                        shadow = Shadow(
                            color = Neon.copy(alpha = 0.55f),
                            offset = Offset.Zero,
                            blurRadius = 22f
                        )
                    )
                )

                Text(
                    text = "_",
                    color = Neon.copy(alpha = underscoreAlpha),
                    fontSize = titleSize,
                    fontWeight = FontWeight.ExtraBold,
                    style = TextStyle(
                        shadow = Shadow(
                            color = Neon.copy(
                                alpha = underscoreAlpha * 0.7f
                            ),
                            offset = Offset.Zero,
                            blurRadius = 22f
                        )
                    )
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

            // =====================================
            // CONNECTION CARDS
            // =====================================

            Spacer(Modifier.height(h * 0.052f))

            TerminalCard(
                title = "SameNet",
                directory = "~/samenet",
                description = "SAME_WIFI  //  NO_ACCOUNT",
                icon = TerminalIcon.WIFI,
                height = cardHeight,
                iconSize = iconSize,
                titleSize = cardTitleSize,
                descriptionSize = descriptionSize,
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
                titleSize = cardTitleSize,
                descriptionSize = descriptionSize,
                onClick = onDifNetClick
            )

            Spacer(Modifier.height(h * 0.075f))
        }
    }
}

// =============================================
// TERMINAL CARD
// =============================================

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

    val interaction = remember {
        MutableInteractionSource()
    }

    val pressed by interaction.collectIsPressedAsState()

    val shape = RoundedCornerShape(16.dp)

    val cardScale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "cardPress"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .scale(cardScale)
            .shadow(
                elevation = if (pressed) 7.dp else 14.dp,
                shape = shape,
                ambientColor = Neon.copy(alpha = 0.30f),
                spotColor = Neon.copy(alpha = 0.38f)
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

                val cw = size.width
                val ch = size.height

                // Main diagonal reflection

                val shine = Path().apply {

                    moveTo(cw * 0.29f, 0f)
                    lineTo(cw * 0.57f, 0f)
                    lineTo(cw * 0.32f, ch)
                    lineTo(cw * 0.05f, ch)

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

                // Secondary reflection

                val shine2 = Path().apply {

                    moveTo(cw * 0.64f, 0f)
                    lineTo(cw * 0.72f, 0f)
                    lineTo(cw * 0.47f, ch)
                    lineTo(cw * 0.39f, ch)

                    close()
                }

                drawPath(
                    shine2,
                    Color.White.copy(alpha = 0.045f)
                )

                // Top glass reflection

                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.13f),
                            Color.White.copy(alpha = 0.025f),
                            Color.Transparent
                        )
                    ),
                    cornerRadius = CornerRadius(16.dp.toPx())
                )

                // Bottom green reflection

                drawRect(
                    brush = Brush.horizontalGradient(
                        listOf(
                            Neon.copy(alpha = 0.07f),
                            Color.Transparent
                        )
                    )
                )
            }
            .border(
                width = 1.4.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Neon,
                        Color(0xFF078D4C),
                        Neon.copy(alpha = 0.85f)
                    )
                ),
                shape = shape
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
    ) {

        // =====================================
        // CARD TERMINAL HEADER
        // =====================================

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
                text = directory,
                color = Muted,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                softWrap = false
            )
        }

        // Header separator

        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Neon.copy(alpha = 0.30f)
                )
        )

        // =====================================
        // CARD CONTENT
        // =====================================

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

            // ICON CONTAINER

            Box(
                modifier = Modifier
                    .size(iconSize)
                    .clip(RoundedCornerShape(11.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF0A472A),
                                Color(0xFF06331F),
                                Color(0xFF021B10)
                            )
                        )
                    )
                    .border(
                        1.3.dp,
                        Neon.copy(alpha = 0.75f),
                        RoundedCornerShape(11.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {

                when (icon) {

                    TerminalIcon.WIFI -> {
                        WifiArtwork(
                            Modifier.fillMaxSize(0.78f)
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

            // TEXT CONTENT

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
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        shadow = Shadow(
                            color = Neon.copy(alpha = 0.35f),
                            offset = Offset.Zero,
                            blurRadius = 13f
                        )
                    )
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

            // OK STATUS

            Text(
                text = "[OK]",
                color = NeonLight,
                fontSize = (titleSize.value * 0.82f).sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                style = TextStyle(
                    shadow = Shadow(
                        color = Neon.copy(alpha = 0.45f),
                        offset = Offset.Zero,
                        blurRadius = 12f
                    )
                )
            )

            Spacer(Modifier.width(5.dp))
        }
    }
}

// =============================================
// TERMINAL DOTS
// =============================================

@Composable
private fun TerminalDot(color: Color) {

    Box(
        Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(color)
    )
}

// =============================================
// WIFI VECTOR ICON
// =============================================

@Composable
private fun WifiArtwork(
    modifier: Modifier = Modifier
) {

    Canvas(modifier) {

        val cx = size.width / 2f
        val cy = size.height / 2f

        val strokeWidth = size.width * 0.065f

        // Three WiFi arcs

        listOf(
            0.94f,
            0.65f,
            0.36f
        ).forEach { factor ->

            val arcWidth = size.width * factor
            val arcHeight = size.height * factor

            drawArc(
                color = Neon,
                startAngle = 220f,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = Offset(
                    cx - arcWidth / 2f,
                    cy - arcHeight / 2f
                ),
                size = Size(
                    arcWidth,
                    arcHeight
                ),
                style = Stroke(
                    width = strokeWidth,
                    cap = StrokeCap.Round
                )
            )
        }

        // WiFi center dot

        drawCircle(
            color = Neon,
            radius = size.width * 0.055f,
            center = Offset(
                cx,
                cy + size.height * 0.31f
            )
        )
    }
}

// =============================================
// GLOBE VECTOR ICON
// =============================================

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

        // Outer circle

        drawCircle(
            color = Neon,
            radius = r,
            center = center,
            style = Stroke(strokeWidth)
        )

        // Vertical longitude

        drawOval(
            color = Neon,
            topLeft = Offset(
                center.x - r * 0.46f,
                center.y - r
            ),
            size = Size(
                r * 0.92f,
                r * 2f
            ),
            style = Stroke(strokeWidth)
        )

        // Horizontal equator

        drawLine(
            color = Neon,
            start = Offset(
                center.x - r,
                center.y
            ),
            end = Offset(
                center.x + r,
                center.y
            ),
            strokeWidth = strokeWidth
        )

        // Upper latitude

        drawArc(
            color = Neon,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(
                center.x - r,
                center.y - r * 0.48f
            ),
            size = Size(
                r * 2f,
                r * 0.96f
            ),
            style = Stroke(strokeWidth)
        )

        // Lower latitude

        drawArc(
            color = Neon,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(
                center.x - r,
                center.y - r * 0.48f
            ),
            size = Size(
                r * 2f,
                r * 0.96f
            ),
            style = Stroke(strokeWidth)
        )
    }
}
package com.autostop.remote

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import kotlin.math.min

private val Black = Color(0xFF000500)
private val Neon = Color(0xFF25F56B)
private val NeonLight = Color(0xFF32FF91)
private val Muted = Color(0xFFA5B9AA)

@Composable
fun DifNetModeScreen(
    email: String,
    onAdminClick: () -> Unit,
    onVictimClick: () -> Unit,
    onSignOutClick: () -> Unit
) {
    ModeScreen(
        command = "./difnet",
        title = "DifNet",
        subtitle = "cross network // internet",
        footer = "> user: $email\n> status: ready_",
        showSignOut = true,
        onSignOutClick = onSignOutClick,
        onAdminClick = onAdminClick,
        onVictimClick = onVictimClick
    )
}

@Composable
fun SameNetModeScreen(
    onAdminClick: () -> Unit,
    onVictimClick: () -> Unit
) {
    ModeScreen(
        command = "./samenet",
        title = "SameNet",
        subtitle = "both phones must be on the same wifi",
        footer = "> status: ready\n> awaiting command_",
        showSignOut = false,
        onSignOutClick = {},
        onAdminClick = onAdminClick,
        onVictimClick = onVictimClick
    )
}

@Composable
private fun ModeScreen(
    command: String,
    title: String,
    subtitle: String,
    footer: String,
    showSignOut: Boolean,
    onSignOutClick: () -> Unit,
    onAdminClick: () -> Unit,
    onVictimClick: () -> Unit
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
            drawRect(Black)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF00351B).copy(alpha = 0.20f),
                        Color.Transparent
                    ),
                    center = Offset(size.width / 2f, size.height * 0.32f),
                    radius = size.width * 0.78f
                ),
                radius = size.width * 0.78f,
                center = Offset(size.width / 2f, size.height * 0.32f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = horizontal),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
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
                    fontSize = (w.value * 0.037f).coerceIn(13f, 25f).sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    softWrap = false
                )
                Spacer(Modifier.width(w * 0.025f))
                Text(
                    text = command,
                    color = Color(0xFFE7F1E9),
                    fontSize = (w.value * 0.037f).coerceIn(13f, 25f).sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1
                )
            }

            Spacer(Modifier.height(h * 0.008f))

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

            Spacer(Modifier.weight(1f))

            val infinite = rememberInfiniteTransition(label = "ModeTitle")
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
                    text = title,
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

            Spacer(Modifier.height(h * 0.010f))

            Text(
                text = subtitle,
                color = Muted,
                fontSize = (w.value * 0.029f).coerceIn(10f, 16f).sp,
                fontFamily = FontFamily.Monospace,
                maxLines = 1
            )

            Spacer(Modifier.height(h * 0.030f))

            Text(
                text = "SELECT_OPERATION_MODE",
                color = Muted,
                fontSize = (w.value * 0.029f).coerceIn(10f, 16f).sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.5.sp,
                maxLines = 1
            )

            Spacer(Modifier.height(h * 0.022f))

            ModeCard(
                title = "Admin Mode",
                directory = "~/admin",
                description = "SEND_COMMANDS  //  CONTROL",
                isAdmin = true,
                height = cardHeight,
                iconSize = iconSize,
                titleSize = (w.value * 0.044f).coerceIn(17f, 27f).sp,
                descriptionSize = (w.value * 0.020f).coerceIn(8f, 12f).sp,
                onClick = onAdminClick
            )

            Spacer(Modifier.height(h * 0.030f))

            ModeCard(
                title = "Victim Mode",
                directory = "~/victim",
                description = "RECEIVE_COMMANDS  //  LISTEN",
                isAdmin = false,
                height = cardHeight,
                iconSize = iconSize,
                titleSize = (w.value * 0.044f).coerceIn(17f, 27f).sp,
                descriptionSize = (w.value * 0.020f).coerceIn(8f, 12f).sp,
                onClick = onVictimClick
            )

            Spacer(Modifier.height(h * 0.028f))

            Text(
                text = footer,
                color = Color(0xFF5A7A66),
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                lineHeight = 19.sp,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.weight(1f))

            if (showSignOut) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF001006))
                        .border(1.dp, Color(0xFF1E5C38), RoundedCornerShape(10.dp))
                        .clickable(onClick = onSignOutClick),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "SIGN OUT",
                        color = Color(0xFF5A7A66),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Spacer(Modifier.height(h * 0.030f))
            }
        }
    }
}

@Composable
private fun ModeCard(
    title: String,
    directory: String,
    description: String,
    isAdmin: Boolean,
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.34f)
                .padding(horizontal = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ModeDot(Color(0xFFFF4545))
            Spacer(Modifier.width(9.dp))
            ModeDot(Color(0xFFFFC928))
            Spacer(Modifier.width(9.dp))
            ModeDot(Color(0xFF28F48A))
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

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color(0xFF20E879).copy(alpha = 0.38f))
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
                if (isAdmin) {
                    GlobeArtwork(Modifier.fillMaxSize(0.78f))
                } else {
                    PhoneArtwork(Modifier.fillMaxSize(0.72f))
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

@Composable
private fun ModeDot(color: Color) {
    Box(
        modifier = Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
private fun GlobeArtwork(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension * 0.46f
        val strokeWidth = size.width * 0.045f
        val stroke = Stroke(width = strokeWidth)

        drawCircle(color = Neon, radius = r, center = center, style = stroke)
        drawOval(
            color = Neon,
            topLeft = Offset(center.x - r * 0.43f, center.y - r),
            size = Size(r * 0.86f, r * 2f),
            style = stroke
        )
        drawLine(
            color = Neon,
            start = Offset(center.x - r, center.y),
            end = Offset(center.x + r, center.y),
            strokeWidth = strokeWidth
        )

        val upper = Path().apply {
            moveTo(center.x - r * 0.83f, center.y - r * 0.48f)
            cubicTo(
                center.x - r * 0.2767f, center.y - r * 0.7267f,
                center.x + r * 0.2767f, center.y - r * 0.7267f,
                center.x + r * 0.83f, center.y - r * 0.48f
            )
        }
        drawPath(path = upper, color = Neon, style = stroke)

        val lower = Path().apply {
            moveTo(center.x - r * 0.83f, center.y + r * 0.48f)
            cubicTo(
                center.x - r * 0.2767f, center.y + r * 0.7267f,
                center.x + r * 0.2767f, center.y + r * 0.7267f,
                center.x + r * 0.83f, center.y + r * 0.48f
            )
        }
        drawPath(path = lower, color = Neon, style = stroke)
    }
}

@Composable
private fun PhoneArtwork(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width * 0.58f
        val h = size.height * 0.92f
        val left = (size.width - w) / 2f
        val top = (size.height - h) / 2f
        val strokeWidth = size.width * 0.055f

        drawRoundRect(
            color = Neon,
            topLeft = Offset(left, top),
            size = Size(w, h),
            cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
            style = Stroke(width = strokeWidth)
        )
        drawLine(
            color = Neon,
            start = Offset(left + w * 0.18f, top + h * 0.14f),
            end = Offset(left + w * 0.82f, top + h * 0.14f),
            strokeWidth = strokeWidth * 0.8f
        )
        drawCircle(
            color = Neon,
            radius = strokeWidth * 0.9f,
            center = Offset(size.width / 2f, top + h * 0.88f)
        )
    }
}

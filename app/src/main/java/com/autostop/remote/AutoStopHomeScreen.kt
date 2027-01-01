package com.autostop.remote

import com.autostop.remote.R

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.ui.draw.drawBehind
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

// ======================================================
// AUTOSTOP COLORS
// ======================================================

private val ASBlack = Color(0xFF000702)
private val ASGreen = Color(0xFF00F477)
private val ASGreenLight = Color(0xFF35FF91)
private val ASGreenDark = Color(0xFF006C3B)
private val ASTextWhite = Color(0xFFE8F5EB)
private val ASMuted = Color(0xFF9BB5A4)

// ======================================================
// MAIN HOME SCREEN
// ======================================================

@Composable
fun AutoStopHomeScreen(
    onSameNetClick: () -> Unit = {},
    onDifNetClick: () -> Unit = {},
    @DrawableRes logoResId: Int? = R.drawable.home_logo
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ASBlack)
    ) {
        val screenWidth = maxWidth
        val screenHeight = maxHeight
        val compact = screenHeight < 680.dp

        val horizontalPadding = screenWidth * 0.052f
        val logoSize = (screenWidth * 0.61f).coerceAtMost(screenHeight * if (compact) 0.29f else 0.265f) 0.29f else 0.265f
        )
        val cardHeight = minOf(
            screenWidth * 0.31f,
            if (compact) 114.dp else 124.dp
        )
        val cardIconSize = minOf(screenWidth * 0.145f, 58.dp)
        val titleSize = if (screenWidth < (40f / 0.074f).dp) (screenWidth.value * 0.074f).sp else 40.sp

        val scrollState = rememberScrollState()

        BackgroundArtwork()

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = screenHeight)
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(scrollState)
                .padding(horizontal = horizontalPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(if (compact) 18.dp else 24.dp))

            // ==========================================
            // TERMINAL HEADER
            // ==========================================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "root@autostop:~$",
                    color = ASGreen,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    softWrap = false
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "./start",
                    color = ASTextWhite,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                ASGreen.copy(alpha = 0.75f),
                                ASGreen.copy(alpha = 0.12f)
                            )
                        )
                    )
            )

            Spacer(Modifier.height(if (compact) 30.dp else 38.dp))

            // ==========================================
            // MAIN LOGO
            // ==========================================
            if (logoResId != null) {
                Box(
                    modifier = Modifier
                        .size(logoSize)
                        .clip(CircleShape)
                        .background(Color(0xFF042015))
                        .border(1.5.dp, ASGreen.copy(alpha = 0.65f), CircleShape)
                        .padding(12.dp),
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
                RemoteLogo(modifier = Modifier.size(logoSize))
            }

            Spacer(Modifier.height(12.dp))

            // ==========================================
            // AUTOSTOP TITLE
            // ==========================================
            val transition = rememberInfiniteTransition(label = "TitlePulse")
            val underscoreAlpha by transition.animateFloat(
                initialValue = 0.2f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 850, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "Underscore"
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Auto",
                    color = ASGreen,
                    fontSize = titleSize,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = "Stop",
                    color = ASGreen,
                    fontSize = titleSize,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = "_",
                    color = ASGreen.copy(alpha = underscoreAlpha),
                    fontSize = titleSize,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = "SELECT_CONNECTION_MODE",
                color = ASMuted,
                fontSize = if (screenWidth < 387.dp) (screenWidth.value * 0.031f).sp else 12.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 0.6.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(if (compact) 28.dp else 36.dp))

            // ==========================================
            // SAMENET CARD
            // ==========================================
            TerminalConnectionCard(
                title = "SameNet",
                directory = "~/samenet",
                description = "SAME_WIFI  //  NO_ACCOUNT",
                type = ConnectionIcon.WIFI,
                height = cardHeight,
                iconSize = cardIconSize,
                onClick = onSameNetClick
            )

            Spacer(Modifier.height(24.dp))

            // ==========================================
            // DIFNET CARD
            // ==========================================
            TerminalConnectionCard(
                title = "DifNet",
                directory = "~/difnet",
                description = "CROSS_NETWORK  //  INTERNET",
                type = ConnectionIcon.GLOBE,
                height = cardHeight,
                iconSize = cardIconSize,
                onClick = onDifNetClick
            )

            Spacer(Modifier.height(if (compact) 35.dp else 55.dp))
        }
    }
}

private enum class ConnectionIcon {
    WIFI,
    GLOBE
}

@Composable
private fun TerminalConnectionCard(
    title: String,
    directory: String,
    description: String,
    type: ConnectionIcon,
    height: Dp,
    iconSize: Dp,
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
                    colors = listOf(
                        Color(0xFF07351F),
                        Color(0xFF021A0D),
                        Color(0xFF001006)
                    )
                )
            )
            .drawBehind {
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            ASGreen.copy(alpha = 0.15f),
                            ASGreen.copy(alpha = 0.045f),
                            Color.Transparent
                        ),
                        startX = 0f,
                        endX = size.width * 0.72f
                    ),
                    cornerRadius = CornerRadius(16.dp.toPx())
                )

                val shinePath = Path().apply {
                    moveTo(size.width * 0.30f, 0f)
                    lineTo(size.width * 0.60f, 0f)
                    lineTo(size.width * 0.30f, size.height)
                    lineTo(size.width * 0.02f, size.height)
                    close()
                }
                drawPath(
                    path = shinePath,
                    brush = Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.10f),
                            Color.White.copy(alpha = 0.025f),
                            Color.Transparent
                        )
                    )
                )

                val secondShine = Path().apply {
                    moveTo(size.width * 0.62f, 0f)
                    lineTo(size.width * 0.69f, 0f)
                    lineTo(size.width * 0.42f, size.height)
                    lineTo(size.width * 0.35f, size.height)
                    close()
                }
                drawPath(secondShine, Color.White.copy(alpha = 0.035f))
            }
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    listOf(
                        ASGreen.copy(alpha = 0.9f),
                        ASGreenDark,
                        ASGreen.copy(alpha = 0.8f)
                    )
                ),
                shape = shape
            )
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.36f)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TerminalDot(Color(0xFFFF4444))
            Spacer(Modifier.width(9.dp))
            TerminalDot(Color(0xFFFFC928))
            Spacer(Modifier.width(9.dp))
            TerminalDot(Color(0xFF24F78A))
            Spacer(Modifier.weight(1f))
            Text(
                text = directory,
                color = ASMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                softWrap = false
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(ASGreen.copy(alpha = 0.30f))
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 13.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(iconSize)
                    .clip(RoundedCornerShape(11.dp))
                    .background(Color(0xFF063B25).copy(alpha = 0.8f))
                    .border(1.2.dp, ASGreen.copy(alpha = 0.75f), RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center
            ) {
                when (type) {
                    ConnectionIcon.WIFI -> WifiIcon(Modifier.fillMaxSize(0.72f))
                    ConnectionIcon.GLOBE -> GlobeIcon(Modifier.fillMaxSize(0.72f))
                }
            }

            Spacer(Modifier.width(13.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    color = ASGreen,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = description,
                    color = ASMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(5.dp))

            Text(
                text = "[OK]",
                color = ASGreen,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                softWrap = false
            )
            Spacer(Modifier.width(7.dp))
        }
    }
}

@Composable
private fun TerminalDot(color: Color) {
    Box(
        modifier = Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
private fun RemoteLogo(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "RemoteOrbit")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing)
        ),
        label = "OrbitRotation"
    )

    Canvas(modifier) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = size.minDimension * 0.35f

        drawArc(
            brush = Brush.linearGradient(listOf(ASGreen, ASGreenLight, ASGreen)),
            startAngle = 132f,
            sweepAngle = 276f,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2, radius * 2),
            style = Stroke(width = radius * 0.16f, cap = StrokeCap.Butt)
        )

        val arcOne = radius * 1.20f
        val arcTwo = radius * 0.92f
        drawArc(
            ASGreen, 220f, 100f, false,
            Offset(center.x - arcOne, center.y - arcOne), Size(arcOne * 2, arcOne * 2),
            style = Stroke(width = radius * 0.15f)
        )
        drawArc(
            ASGreen, 220f, 100f, false,
            Offset(center.x - arcTwo, center.y - arcTwo), Size(arcTwo * 2, arcTwo * 2),
            style = Stroke(width = radius * 0.14f)
        )

        repeat(4) { index ->
            val angle = Math.toRadians((rotation + index * 90f).toDouble())
            val orbitRadius = radius * 1.48f
            val point = Offset(
                center.x + orbitRadius * cos(angle).toFloat(),
                center.y + orbitRadius * sin(angle).toFloat()
            )
            drawCircle(ASGreen.copy(alpha = 0.14f), radius * 0.075f, point)
            drawCircle(ASGreen, radius * 0.035f, point)
        }

        val remoteWidth = radius * 0.39f
        val remoteHeight = radius * 0.98f
        val remoteLeft = center.x - remoteWidth / 2
        val remoteTop = center.y - remoteHeight / 2

        drawRoundRect(
            color = ASGreen,
            topLeft = Offset(remoteLeft, remoteTop),
            size = Size(remoteWidth, remoteHeight),
            cornerRadius = CornerRadius(radius * 0.07f),
            style = Stroke(width = radius * 0.018f)
        )

        drawCircle(
            Color(0xFFFF263D),
            radius * 0.043f,
            Offset(center.x, remoteTop + remoteHeight * 0.13f)
        )

        val gearCenter = Offset(center.x, center.y - remoteHeight * 0.04f)
        drawCircle(ASGreen, radius * 0.105f, gearCenter, style = Stroke(width = radius * 0.035f))
        drawCircle(ASGreen, radius * 0.038f, gearCenter)

        val markSize = radius * 0.035f
        listOf(
            Offset(0f, -1f),
            Offset(0f, 1f),
            Offset(-1f, 0f),
            Offset(1f, 0f)
        ).forEach { direction ->
            val p = Offset(
                gearCenter.x + direction.x * radius * 0.14f,
                gearCenter.y + direction.y * radius * 0.14f
            )
            drawCircle(ASGreen, markSize, p)
        }

        val buttonRadius = radius * 0.035f
        listOf(-1f, 1f).forEach { x ->
            listOf(0.28f, 0.40f).forEach { y ->
                drawRoundRect(
                    color = ASGreen,
                    topLeft = Offset(
                        center.x + x * remoteWidth * 0.27f - buttonRadius * 1.5f,
                        center.y + remoteHeight * y
                    ),
                    size = Size(buttonRadius * 3f, buttonRadius * 1.9f),
                    cornerRadius = CornerRadius(buttonRadius)
                )
            }
        }
    }
}

@Composable
private fun WifiIcon(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        listOf(0.95f, 0.68f, 0.40f).forEach { scale ->
            val width = size.width * scale
            val height = size.height * scale
            drawArc(
                color = ASGreen,
                startAngle = 220f,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = Offset(centerX - width / 2, centerY - height / 2),
                size = Size(width, height),
                style = Stroke(width = size.width * 0.065f, cap = StrokeCap.Round)
            )
        }
        drawCircle(
            color = ASGreen,
            radius = size.width * 0.055f,
            center = Offset(centerX, centerY + size.height * 0.30f)
        )
    }
}

@Composable
private fun GlobeIcon(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = size.minDimension * 0.46f

        drawCircle(color = ASGreen, radius = radius, center = center, style = Stroke(width = size.width * 0.045f))
        drawOval(
            color = ASGreen,
            topLeft = Offset(center.x - radius * 0.48f, center.y - radius),
            size = Size(radius * 0.96f, radius * 2),
            style = Stroke(width = size.width * 0.04f)
        )
        drawLine(
            color = ASGreen,
            start = Offset(center.x - radius, center.y),
            end = Offset(center.x + radius, center.y),
            strokeWidth = size.width * 0.04f
        )
        drawArc(
            color = ASGreen,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius * 0.48f),
            size = Size(radius * 2, radius * 0.96f),
            style = Stroke(width = size.width * 0.035f)
        )
        drawArc(
            color = ASGreen,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius * 0.48f),
            size = Size(radius * 2, radius * 0.96f),
            style = Stroke(width = size.width * 0.035f)
        )
    }
}

@Composable
private fun BackgroundArtwork() {
    Canvas(Modifier.fillMaxSize()) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF00351A).copy(alpha = 0.25f), Color.Transparent),
                center = Offset(size.width / 2, size.height * 0.18f),
                radius = size.width * 0.85f
            ),
            radius = size.width * 0.85f,
            center = Offset(size.width / 2, size.height * 0.18f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF00351A).copy(alpha = 0.25f), Color.Transparent),
                center = Offset(size.width * 0.5f, size.height * 0.92f),
                radius = size.width * 0.9f
            ),
            radius = size.width * 0.9f,
            center = Offset(size.width * 0.5f, size.height * 0.92f)
        )
    }
}

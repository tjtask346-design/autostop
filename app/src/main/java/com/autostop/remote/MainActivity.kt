package com.autostop.remote

import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

private object TerminalColors {
    val Background = Color(0xFF020603)
    val TerminalGreen = Color(0xFF39FF6E)
    val DimGreenGray = Color(0xFF96BEA0)
    val PanelTint = Color(0xFF04200F).copy(alpha = 0.46f)
    val BorderGreen = Color(0xFF39FF6E).copy(alpha = 0.85f)
    val RedDot = Color(0xFFFF2828)
    val YellowDot = Color(0xFFFFC83B)
    val RemoteFill = Color(0xFF030A05)
    val CrispWhite = Color(0xFFE9F7EE)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        @Suppress("DEPRECATION")
        window.statusBarColor = AndroidColor.TRANSPARENT
        @Suppress("DEPRECATION")
        window.navigationBarColor = AndroidColor.TRANSPARENT

        setContent {
            AutoStopTerminalHomeScreen(
                onSameNet = { /* TODO: wire SameNet flow */ },
                onDifNet = { /* TODO: wire DifNet flow */ }
            )
        }
    }
}

@Composable
fun AutoStopTerminalHomeScreen(
    onSameNet: () -> Unit,
    onDifNet: () -> Unit
) {
    val supportsApi31Blur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val density = LocalDensity.current

    var rootSize by remember { mutableLongStateOf(0L) }
    val rootW = (rootSize shr 32).toInt()
    val rootH = (rootSize and 0xFFFFFFFFL).toInt()

    var sameNetPos by remember { mutableLongStateOf(0L) }
    val sameNetX = (sameNetPos shr 32).toInt()
    val sameNetY = (sameNetPos and 0xFFFFFFFFL).toInt()

    var difNetPos by remember { mutableLongStateOf(0L) }
    val difNetX = (difNetPos shr 32).toInt()
    val difNetY = (difNetPos and 0xFFFFFFFFL).toInt()

    var elapsedMs by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        var lastEmitMs = 0L
        val frameIntervalMs = 33L
        while (true) {
            withFrameMillis { frameMs ->
                if (frameMs - lastEmitMs >= frameIntervalMs) {
                    lastEmitMs = frameMs
                    elapsedMs = frameMs
                }
            }
        }
    }

    val blinkTransition = rememberInfiniteTransition(label = "cursor_blink")
    val cursorAlpha by blinkTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 530, delayMillis = 0),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursor_alpha"
    )

    val panelMargin = 24.dp
    val panelHeight = 112.dp
    val panelShape = RoundedCornerShape(8.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TerminalColors.Background)
            .onSizeChanged { sz ->
                rootSize = (sz.width.toLong() shl 32) or (sz.height.toLong() and 0xFFFFFFFFL)
            }
    ) {
        MatrixTerminalBackground(
            timeMs = elapsedMs,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "root@autostop:~$",
                    color = TerminalColors.TerminalGreen,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "./start",
                    color = TerminalColors.CrispWhite.copy(alpha = 0.88f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(TerminalColors.TerminalGreen.copy(alpha = 0.5f))
            )

            Spacer(modifier = Modifier.height(28.dp))

            val logoSize = 144.dp
            Box(
                modifier = Modifier.size(logoSize),
                contentAlignment = Alignment.Center
            ) {
                if (supportsApi31Blur) {
                    AutoStopLogoCanvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(0.65f)
                            .blur(18.dp)
                    )
                }
                AutoStopLogoCanvas(modifier = Modifier.fillMaxSize())
            }

            Spacer(modifier = Modifier.height(18.dp))

            Box(contentAlignment = Alignment.Center) {
                if (supportsApi31Blur) {
                    AutoStopWordmark(
                        cursorAlpha = cursorAlpha,
                        modifier = Modifier
                            .alpha(0.55f)
                            .blur(18.dp)
                    )
                }
                AutoStopWordmark(cursorAlpha = cursorAlpha)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "SELECT_CONNECTION_MODE",
                color = TerminalColors.DimGreenGray,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                letterSpacing = 3.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            val panelHeightPx = with(density) { panelHeight.roundToPx().coerceAtLeast(1) }

            GlassTerminalPanel(
                pathLabel = "~/samenet",
                title = "SameNet",
                subtitle = "SAME_WIFI  //  NO_ACCOUNT",
                isWifi = true,
                onClick = onSameNet,
                supportsApi31Blur = supportsApi31Blur,
                timeMs = elapsedMs,
                rootWidthPx = rootW,
                rootHeightPx = rootH,
                panelXpx = sameNetX,
                panelYpx = sameNetY,
                panelHeightPx = panelHeightPx,
                shape = panelShape,
                height = panelHeight,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = panelMargin)
            )

            Spacer(modifier = Modifier.height(16.dp))

            GlassTerminalPanel(
                pathLabel = "~/difnet",
                title = "DifNet",
                subtitle = "CROSS_NETWORK  //  INTERNET",
                isWifi = false,
                onClick = onDifNet,
                supportsApi31Blur = supportsApi31Blur,
                timeMs = elapsedMs,
                rootWidthPx = rootW,
                rootHeightPx = rootH,
                panelXpx = difNetX,
                panelYpx = difNetY,
                panelHeightPx = panelHeightPx,
                shape = panelShape,
                height = panelHeight,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = panelMargin)
            )

            LaunchedEffect(rootW, rootH) {
                if (rootW > 0 && rootH > 0) {
                    val marginPx = with(density) { panelMargin.roundToPx() }
                    val topEstPx = with(density) {
                        (48.dp + 28.dp + 144.dp + 18.dp + 42.dp + 6.dp + 18.dp + 32.dp).roundToPx()
                    }
                    val stepPx = with(density) { (panelHeight + 16.dp).roundToPx() }
                    sameNetPos = (marginPx.toLong() shl 32) or (topEstPx.toLong() and 0xFFFFFFFFL)
                    difNetPos = (marginPx.toLong() shl 32) or ((topEstPx + stepPx).toLong() and 0xFFFFFFFFL)
                }
            }

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun AutoStopWordmark(
    cursorAlpha: Float,
    modifier: Modifier = Modifier
) {
    val text = buildAnnotatedString {
        withStyle(
            SpanStyle(
                color = TerminalColors.TerminalGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                fontFamily = FontFamily.Monospace
            )
        ) {
            append("AutoStop")
        }
        withStyle(
            SpanStyle(
                color = TerminalColors.TerminalGreen.copy(alpha = cursorAlpha),
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                fontFamily = FontFamily.Monospace
            )
        ) {
            append("_")
        }
    }
    Text(text = text, modifier = modifier)
}

@Composable
private fun GlassTerminalPanel(
    pathLabel: String,
    title: String,
    subtitle: String,
    isWifi: Boolean,
    onClick: () -> Unit,
    supportsApi31Blur: Boolean,
    timeMs: Long,
    rootWidthPx: Int,
    rootHeightPx: Int,
    panelXpx: Int,
    panelYpx: Int,
    panelHeightPx: Int,
    shape: RoundedCornerShape,
    height: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(height)
            .clip(shape)
            .clickable(onClick = onClick)
    ) {
        if (supportsApi31Blur && rootWidthPx > 0 && rootHeightPx > 0) {
            val padPx = panelHeightPx
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
            ) {
                MatrixTerminalBackground(
                    timeMs = timeMs,
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = -panelXpx + padPx / 2,
                                y = -panelYpx + padPx / 2
                            )
                        }
                        .size(
                            width = with(LocalDensity.current) { (rootWidthPx + padPx).toDp() },
                            height = with(LocalDensity.current) { (rootHeightPx + padPx).toDp() }
                        )
                        .blur(22.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(TerminalColors.PanelTint)
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    start = Offset(0f, size.height),
                    end = Offset(size.width, 0f)
                ),
                size = size
            )
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.18f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = size.height * 0.20f
                ),
                size = Size(size.width, size.height * 0.20f)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(BorderStroke(1.dp, TerminalColors.BorderGreen), shape)
        )

        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(TerminalColors.RedDot)
                    )
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(TerminalColors.YellowDot)
                    )
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(TerminalColors.TerminalGreen)
                    )
                }
                Text(
                    text = pathLabel,
                    color = TerminalColors.DimGreenGray,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(TerminalColors.TerminalGreen.copy(alpha = 0.6f))
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .border(1.dp, TerminalColors.TerminalGreen, RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(30.dp)) {
                        if (isWifi) {
                            drawWifiIcon()
                        } else {
                            drawGlobeIcon()
                        }
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = TerminalColors.TerminalGreen,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        color = TerminalColors.DimGreenGray,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp
                    )
                }

                Text(
                    text = "[OK]",
                    color = TerminalColors.TerminalGreen,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun DrawScope.drawWifiIcon() {
    val stroke = Stroke(width = 2.6f, cap = StrokeCap.Round)
    val cx = size.width / 2f
    val baseY = size.height * 0.80f

    listOf(0.32f, 0.56f, 0.80f).forEach { rFrac ->
        val radius = size.minDimension * rFrac
        drawArc(
            color = TerminalColors.TerminalGreen,
            startAngle = 215f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(cx - radius, baseY - radius),
            size = Size(radius * 2f, radius * 2f),
            style = stroke
        )
    }
    drawCircle(
        color = TerminalColors.TerminalGreen,
        radius = 3.2f,
        center = Offset(cx, baseY)
    )
}

private fun DrawScope.drawGlobeIcon() {
    val stroke = Stroke(width = 2.2f)
    val r = size.minDimension * 0.44f
    val center = Offset(size.width / 2f, size.height / 2f)

    drawCircle(
        color = TerminalColors.TerminalGreen,
        radius = r,
        center = center,
        style = stroke
    )
    drawLine(
        color = TerminalColors.TerminalGreen,
        start = Offset(center.x - r, center.y),
        end = Offset(center.x + r, center.y),
        strokeWidth = 2.2f
    )
    drawLine(
        color = TerminalColors.TerminalGreen,
        start = Offset(center.x, center.y - r),
        end = Offset(center.x, center.y + r),
        strokeWidth = 2.2f
    )
    drawOval(
        color = TerminalColors.TerminalGreen,
        topLeft = Offset(center.x - r * 0.52f, center.y - r),
        size = Size(r * 1.04f, r * 2f),
        style = stroke
    )
}

@Composable
private fun AutoStopLogoCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val d = size.minDimension
        val center = Offset(size.width / 2f, size.height / 2f)
        val strokeCap = StrokeCap.Butt

        val largeDiameter = d * 1.000f
        drawArc(
            color = TerminalColors.TerminalGreen,
            startAngle = -38f,
            sweepAngle = 256f,
            useCenter = false,
            topLeft = Offset(center.x - largeDiameter / 2f, center.y - largeDiameter / 2f),
            size = Size(largeDiameter, largeDiameter),
            style = Stroke(width = d * 0.102f, cap = strokeCap)
        )

        val outerDiameter = d * 1.221f
        drawArc(
            color = TerminalColors.TerminalGreen,
            startAngle = 224f,
            sweepAngle = 92f,
            useCenter = false,
            topLeft = Offset(center.x - outerDiameter / 2f, center.y - outerDiameter / 2f),
            size = Size(outerDiameter, outerDiameter),
            style = Stroke(width = d * 0.079f, cap = strokeCap)
        )

        val innerDiameter = d * 0.929f
        drawArc(
            color = TerminalColors.TerminalGreen,
            startAngle = 230f,
            sweepAngle = 80f,
            useCenter = false,
            topLeft = Offset(center.x - innerDiameter / 2f, center.y - innerDiameter / 2f),
            size = Size(innerDiameter, innerDiameter),
            style = Stroke(width = d * 0.081f, cap = strokeCap)
        )

        val remoteW = d * 0.247f
        val remoteH = d * 0.555f
        val remoteLeft = center.x - remoteW / 2f
        val remoteTop = center.y - remoteH / 2f
        val remoteCorner = CornerRadius(d * 0.04f, d * 0.04f)

        drawRoundRect(
            color = TerminalColors.RemoteFill,
            topLeft = Offset(remoteLeft, remoteTop),
            size = Size(remoteW, remoteH),
            cornerRadius = remoteCorner
        )
        drawRoundRect(
            color = TerminalColors.TerminalGreen,
            topLeft = Offset(remoteLeft, remoteTop),
            size = Size(remoteW, remoteH),
            cornerRadius = remoteCorner,
            style = Stroke(width = 2.dp.toPx())
        )

        drawCircle(
            color = TerminalColors.RedDot,
            radius = (d * 0.045f) / 2f,
            center = Offset(center.x, remoteTop + remoteH * 0.16f)
        )

        val dpadCenter = Offset(center.x, remoteTop + remoteH * 0.45f)
        val ringOuterR = (d * 0.154f) / 2f
        val ringInnerR = (d * 0.085f) / 2f
        val coreR = (d * 0.049f) / 2f

        drawCircle(TerminalColors.TerminalGreen, radius = ringOuterR, center = dpadCenter)
        drawCircle(TerminalColors.Background, radius = ringInnerR, center = dpadCenter)

        val triSize = d * 0.022f
        val midR = (ringOuterR + ringInnerR) / 2f
        listOf(0.0, PI / 2.0, PI, 3.0 * PI / 2.0).forEach { ang ->
            val tx = dpadCenter.x + (cos(ang) * midR).toFloat()
            val ty = dpadCenter.y + (sin(ang) * midR).toFloat()
            val path = Path().apply {
                moveTo(tx + (cos(ang) * triSize).toFloat(), ty + (sin(ang) * triSize).toFloat())
                val a1 = ang + 2.35
                val a2 = ang - 2.35
                lineTo(tx + (cos(a1) * triSize * 0.72f).toFloat(), ty + (sin(a1) * triSize * 0.72f).toFloat())
                lineTo(tx + (cos(a2) * triSize * 0.72f).toFloat(), ty + (sin(a2) * triSize * 0.72f).toFloat())
                close()
            }
            drawPath(path, color = TerminalColors.Background)
        }
        drawCircle(TerminalColors.TerminalGreen, radius = coreR, center = dpadCenter)

        val pillW = d * 0.060f
        val pillH = d * 0.038f
        val gapX = d * 0.016f
        val gapY = d * 0.014f
        val startX = center.x - pillW - gapX / 2f
        val startY = remoteTop + remoteH * 0.70f

        for (r in 0..1) {
            for (c in 0..1) {
                drawRoundRect(
                    color = TerminalColors.TerminalGreen,
                    topLeft = Offset(startX + c * (pillW + gapX), startY + r * (pillH + gapY)),
                    size = Size(pillW, pillH),
                    cornerRadius = CornerRadius(pillH / 2f, pillH / 2f)
                )
            }
        }
    }
}

@Composable
private fun MatrixTerminalBackground(
    timeMs: Long,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val colWidthPx = with(density) { 14.dp.toPx() }
    val gridStepPx = with(density) { 18.dp.toPx() }
    val rowHeightPx = colWidthPx * 1.15f

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val gridColor = TerminalColors.TerminalGreen.copy(alpha = 0.08f)
        var gx = 0f
        while (gx <= w) {
            drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
            gx += gridStepPx
        }
        var gy = 0f
        while (gy <= h) {
            drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
            gy += gridStepPx
        }

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(TerminalColors.TerminalGreen.copy(alpha = 0.10f), Color.Transparent),
                center = Offset(w * 0.12f, h * 0.10f),
                radius = maxOf(w, h) * 0.45f
            ),
            radius = maxOf(w, h) * 0.45f,
            center = Offset(w * 0.12f, h * 0.10f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(TerminalColors.TerminalGreen.copy(alpha = 0.10f), Color.Transparent),
                center = Offset(w * 0.88f, h * 0.90f),
                radius = maxOf(w, h) * 0.45f
            ),
            radius = maxOf(w, h) * 0.45f,
            center = Offset(w * 0.88f, h * 0.90f)
        )

        val cols = (w / colWidthPx).toInt().coerceAtLeast(1)
        val rows = (h / rowHeightPx).toInt().coerceAtLeast(1) + 2
        val tSec = timeMs / 1000f
        val timeBucket = timeMs / 120L

        for (col in 0 until cols) {
            val speedDp = 60f + ((col * 73) % 101)
            val speedPx = with(density) { speedDp.dp.toPx() }
            val trailLen = 10 + ((col * 37) % 9)
            val delaySec = ((col * 19) % 45) * 0.1f

            val cyclePx = h + trailLen * rowHeightPx
            val rawDist = ((tSec + delaySec) * speedPx) % cyclePx
            val headRow = floor((rawDist / rowHeightPx)).toInt()

            val x = col * colWidthPx + colWidthPx * 0.18f

            for (offset in 0 until trailLen) {
                val row = headRow - offset
                if (row < 0 || row >= rows) continue
                val y = row * rowHeightPx

                val isHead = offset == 0
                val fade = if (isHead) {
                    0.55f
                } else {
                    0.55f * (1f - (offset.toFloat() / trailLen.toFloat())).coerceIn(0f, 1f) * 0.72f
                }
                if (fade <= 0.01f) continue

                val seed = (col * 10007 + row * 97 + timeBucket.toInt() * 31)
                val bit = if (deterministicBit(seed) == 0) "0" else "1"

                drawContext.canvas.nativeCanvas.drawText(
                    bit,
                    x,
                    y,
                    android.graphics.Paint().apply {
                        color = android.graphics.Color.argb(
                            (fade * 255f).toInt().coerceIn(0, 255),
                            0x39,
                            0xFF,
                            0x6E
                        )
                        textSize = colWidthPx * 0.88f
                        typeface = android.graphics.Typeface.MONOSPACE
                        isAntiAlias = true
                    }
                )
            }
        }
    }
}

private fun deterministicBit(seed: Int): Int {
    var x = seed
    x = x xor (x ushr 16)
    x *= 0x7feb352d.toInt()
    x = x xor (x ushr 15)
    x *= 0x846ca68b.toInt()
    x = x xor (x ushr 16)
    return x and 1
}

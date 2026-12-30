package com.autostop.remote.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.min

private val Bg = Color(0xFF000000)
private val Neon = Color(0xFF2DFF7A)
private val Gray = Color(0xFF9DB8A8)

private const val DESIGN_W = 679f
private const val DESIGN_H = 1360f

@Composable
fun HomeScreen(
    onSameNet: () -> Unit = {},
    onDifNet: () -> Unit = {}
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter
    ) {
        val scale = (maxWidth.value / DESIGN_W).coerceIn(0.45f, 1.35f)
        val contentW = (DESIGN_W * scale).dp
        val contentH = min(maxHeight.value, DESIGN_H * scale).coerceAtLeast(DESIGN_H * scale * 0.85f).dp

        Box(
            modifier = Modifier
                .width(contentW)
                .height((DESIGN_H * scale).dp)
        ) {
            // Terminal header
            Row(
                modifier = Modifier
                    .offset(x = (26f * scale).dp, y = (28f * scale).dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "root@autostop:~$",
                    color = Neon,
                    fontSize = (24f * scale).sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false
                )
                Spacer(Modifier.width((16f * scale).dp))
                Text(
                    text = "./start",
                    color = Color.White,
                    fontSize = (24f * scale).sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false
                )
            }

            // Header divider
            Canvas(
                Modifier
                    .offset(x = (25f * scale).dp, y = (76f * scale).dp)
                    .size(width = (629f * scale).dp, height = (1.5f * scale).dp)
            ) {
                drawRect(Neon.copy(alpha = .5f))
            }

            // Main logo
            RemoteLogo(
                Modifier
                    .offset(
                        x = (145f * scale).dp,
                        y = (118f * scale).dp
                    )
                    .size(
                        width = (390f * scale).dp,
                        height = (390f * scale).dp
                    )
            )

            // App title
            Box(
                modifier = Modifier
                    .offset(x = (40f * scale).dp, y = (536f * scale).dp)
                    .width((599f * scale).dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "AutoStop_",
                    color = Neon,
                    fontSize = (56f * scale).sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    style = TextStyle(
                        shadow = Shadow(
                            color = Neon.copy(alpha = .75f),
                            offset = Offset.Zero,
                            blurRadius = 20f * scale
                        )
                    )
                )
            }

            // Subtitle
            Box(
                modifier = Modifier
                    .offset(x = (40f * scale).dp, y = (618f * scale).dp)
                    .width((599f * scale).dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "SELECT_CONNECTION_MODE",
                    color = Gray,
                    fontSize = (21f * scale).sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false
                )
            }

            // SameNet card
            ConnectionCard(
                modifier = Modifier
                    .offset(
                        x = (35f * scale).dp,
                        y = (684f * scale).dp
                    )
                    .size(
                        width = (609f * scale).dp,
                        height = (224f * scale).dp
                    ),
                path = "~/samenet",
                title = "SameNet",
                subtitle = "SAME_WIFI  //  NO_ACCOUNT",
                type = ConnectionType.WIFI,
                scale = scale,
                onClick = onSameNet
            )

            // DifNet card
            ConnectionCard(
                modifier = Modifier
                    .offset(
                        x = (35f * scale).dp,
                        y = (944f * scale).dp
                    )
                    .size(
                        width = (609f * scale).dp,
                        height = (224f * scale).dp
                    ),
                path = "~/difnet",
                title = "DifNet",
                subtitle = "CROSS_NETWORK  //  INTERNET",
                type = ConnectionType.GLOBE,
                scale = scale,
                onClick = onDifNet
            )
        }
    }
}

@Composable
private fun RemoteLogo(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val sx = size.width / 390f
        val sy = size.height / 390f
        fun p(x: Float, y: Float) = Offset(x * sx, y * sy)

        val c = p(195f, 195f)
        val radius = 172f * sx
        val thickness = 24f * sx

        // Distinct segmented arcs with clear gaps (avoids overlapping glow seams)
        val arcs = listOf(
            Triple(-142f, 52f, radius),
            Triple(-74f, 52f, radius),
            Triple(-6f, 224f, radius),
            Triple(-128f, 84f, 136f * sx)
        )
        arcs.forEach { (start, sweep, r) ->
            drawArc(
                color = Neon.copy(alpha = .16f),
                startAngle = start,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(c.x - r, c.y - r),
                size = Size(r * 2, r * 2),
                style = Stroke(width = thickness + 18f * sx, cap = StrokeCap.Round)
            )
            drawArc(
                color = Neon,
                startAngle = start,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(c.x - r, c.y - r),
                size = Size(r * 2, r * 2),
                style = Stroke(width = thickness, cap = StrokeCap.Round)
            )
        }

        // Remote controller
        val rw = 84f * sx
        val rh = 186f * sy
        val left = c.x - rw / 2
        val top = c.y - rh / 2 + 6f * sy

        drawRoundRect(
            color = Color.Black,
            topLeft = Offset(left, top),
            size = Size(rw, rh),
            cornerRadius = CornerRadius(15f * sx)
        )
        drawRoundRect(
            color = Neon,
            topLeft = Offset(left, top),
            size = Size(rw, rh),
            cornerRadius = CornerRadius(15f * sx),
            style = Stroke(3f * sx)
        )

        // Red power indicator
        drawCircle(
            Color(0xFFFF3030),
            radius = 8f * sx,
            center = Offset(c.x, top + 24f * sy)
        )

        // D-pad
        val dp = Offset(c.x, top + 78f * sy)
        drawCircle(Neon, radius = 20f * sx, center = dp, style = Stroke(7.5f * sx))
        drawCircle(Neon, radius = 7.5f * sx, center = dp)

        val directions = listOf(0f to -1f, 0f to 1f, -1f to 0f, 1f to 0f)
        directions.forEach { (dx, dy) ->
            val path = Path().apply {
                moveTo(dp.x + dx * 28f * sx, dp.y + dy * 28f * sy)
                lineTo(dp.x + (dy * 6.5f + dx * 18.5f) * sx, dp.y + (dx * 6.5f + dy * 18.5f) * sy)
                lineTo(dp.x + (-dy * 6.5f + dx * 18.5f) * sx, dp.y + (-dx * 6.5f + dy * 18.5f) * sy)
                close()
            }
            drawPath(path, Neon)
        }

        // Four remote buttons
        listOf(-18f, 18f).forEach { dx ->
            listOf(128f, 150f).forEach { dy ->
                drawRoundRect(
                    color = Neon,
                    topLeft = Offset(c.x + (dx - 11f) * sx, top + dy * sy),
                    size = Size(22f * sx, 13f * sy),
                    cornerRadius = CornerRadius(7f * sx)
                )
            }
        }
    }
}

private enum class ConnectionType { WIFI, GLOBE }

@Composable
private fun ConnectionCard(
    modifier: Modifier,
    path: String,
    title: String,
    subtitle: String,
    type: ConnectionType,
    scale: Float,
    onClick: () -> Unit
) {
    val headerH = 54f * scale
    Box(
        modifier = modifier
            .clip(RoundedCornerShape((16f * scale).dp))
            .clickable { onClick() }
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF0B2417), Color(0xFF03130A), Color(0xFF0A2013))
                ),
                cornerRadius = CornerRadius(16f * scale)
            )
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF14301F), Color(0xFF06170D)),
                    endY = headerH
                ),
                size = Size(w, headerH)
            )
            val glass = Path().apply {
                moveTo(w * .30f, headerH)
                lineTo(w * .59f, headerH)
                lineTo(w * .28f, h)
                lineTo(0f, h)
                close()
            }
            drawPath(glass, Color.White.copy(alpha = .055f))

            drawLine(
                color = Neon.copy(alpha = .55f),
                start = Offset(0f, headerH),
                end = Offset(w, headerH),
                strokeWidth = 1f * scale
            )
            drawRoundRect(
                color = Neon.copy(alpha = .8f),
                cornerRadius = CornerRadius(16f * scale),
                style = Stroke(1.5f * scale)
            )
        }

        // Header dots + path
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(headerH.dp)
                .padding(horizontal = (18f * scale).dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(Color(0xFFFF3B30), Color(0xFFFFB300), Neon).forEachIndexed { idx, color ->
                Box(
                    Modifier
                        .size((17f * scale).dp)
                        .clip(CircleShape)
                        .background(color)
                )
                if (idx != 2) Spacer(Modifier.width((12f * scale).dp))
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = path,
                color = Gray,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = (19f * scale).sp,
                maxLines = 1,
                softWrap = false
            )
        }

        // Body row (no fixed-width text clipping)
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = headerH.dp)
                .padding(horizontal = (22f * scale).dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size((96f * scale).dp)
                    .clip(RoundedCornerShape((14f * scale).dp))
                    .background(Color(0xFF062B16)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    drawRoundRect(
                        color = Neon.copy(alpha = .7f),
                        cornerRadius = CornerRadius(14f * scale),
                        style = Stroke(1.5f * scale)
                    )
                }
                when (type) {
                    ConnectionType.WIFI -> WifiIcon(scale)
                    ConnectionType.GLOBE -> GlobeIcon(scale)
                }
            }

            Spacer(Modifier.width((18f * scale).dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    color = Neon,
                    fontSize = (38f * scale).sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height((4f * scale).dp))
                Text(
                    text = subtitle,
                    color = Gray,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = (17f * scale).sp,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width((10f * scale).dp))

            Text(
                text = "[OK]",
                color = Neon,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = (32f * scale).sp,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun WifiIcon(scale: Float) {
    Canvas(Modifier.size((62f * scale).dp)) {
        val c = Offset(center.x, size.height * .82f)
        listOf(.95f, .68f, .42f).forEach { factor ->
            val r = size.minDimension * factor / 1.4f
            drawArc(
                color = Neon,
                startAngle = -140f,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = Offset(c.x - r, c.y - r),
                size = Size(r * 2, r * 2),
                style = Stroke(width = 5f * scale, cap = StrokeCap.Round)
            )
        }
        drawCircle(color = Neon, radius = 6f * scale, center = c)
    }
}

@Composable
private fun GlobeIcon(scale: Float) {
    Canvas(Modifier.size((66f * scale).dp)) {
        val r = size.minDimension / 2 - 3f * scale
        val stroke = Stroke(width = 3.5f * scale)
        drawCircle(color = Neon, radius = r, center = center, style = stroke)
        drawOval(
            color = Neon,
            topLeft = Offset(center.x - r * .45f, center.y - r),
            size = Size(r * .9f, r * 2),
            style = stroke
        )
        drawLine(
            color = Neon,
            start = Offset(center.x - r, center.y),
            end = Offset(center.x + r, center.y),
            strokeWidth = 3.5f * scale
        )
    }
}

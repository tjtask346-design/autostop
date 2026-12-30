
package com.autostop.remote.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.graphics.Shadow
import kotlin.math.min

private val Bg = Color(0xFF000000)
private val Neon = Color(0xFF2DFF7A)
private val Gray = Color(0xFF9DB8A8)

private const val DESIGN_W = 679f
private const val DESIGN_H = 1536f

@Composable
fun HomeScreen(
    onSameNet: () -> Unit = {},
    onDifNet: () -> Unit = {}
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg),
        contentAlignment = Alignment.Center
    ) {
        val scale = min(
            maxWidth.value / DESIGN_W,
            maxHeight.value / DESIGN_H
        )

        Box(
            modifier = Modifier
                .width((DESIGN_W * scale).dp)
                .height((DESIGN_H * scale).dp)
        ) {

            // Terminal header
            DesignText(
                "root@autostop:~$",
                26f, 34f, 245f, 38f,
                25f, Neon, scale,
                mono = true,
                bold = true
            )

            DesignText(
                "./start",
                297f, 34f, 150f, 38f,
                25f, Color.White, scale,
                mono = true,
                bold = true
            )

            // Header divider
            Canvas(
                Modifier
                    .offset(25f.dp, 81f.dp)
                    .size(630f.dp, 1f.dp)
            ) {
                drawRect(
                    Neon.copy(alpha = .45f)
                )
            }

            // Main logo
            RemoteLogo(
                Modifier
                    .offset(
                        x = (145f * scale).dp,
                        y = (145f * scale).dp
                    )
                    .size(
                        width = (390f * scale).dp,
                        height = (410f * scale).dp
                    )
            )

            // App title
            DesignText(
                "AutoStop_",
                150f, 597f, 380f, 68f,
                57f, Neon, scale,
                bold = true,
                center = true,
                glow = true
            )

            // Subtitle
            DesignText(
                "SELECT_CONNECTION_MODE",
                160f, 680f, 360f, 30f,
                21f, Gray, scale,
                mono = true,
                bold = true,
                center = true
            )

            // SameNet card
            ConnectionCard(
                modifier = Modifier
                    .offset(
                        x = (35f * scale).dp,
                        y = (743f * scale).dp
                    )
                    .size(
                        width = (610f * scale).dp,
                        height = (211f * scale).dp
                    ),
                path = "~/samenet",
                title = "SameNet",
                subtitle = "SAME_WIFI   //   NO_ACCOUNT",
                type = ConnectionType.WIFI,
                scale = scale,
                onClick = onSameNet
            )

            // DifNet card
            ConnectionCard(
                modifier = Modifier
                    .offset(
                        x = (35f * scale).dp,
                        y = (999f * scale).dp
                    )
                    .size(
                        width = (610f * scale).dp,
                        height = (211f * scale).dp
                    ),
                path = "~/difnet",
                title = "DifNet",
                subtitle = "CROSS_NETWORK   //   INTERNET",
                type = ConnectionType.GLOBE,
                scale = scale,
                onClick = onDifNet
            )
        }
    }
}

// ------------------------------------------------
// RESPONSIVE TEXT
// ------------------------------------------------

@Composable
private fun DesignText(
    value: String,
    x: Float,
    y: Float,
    width: Float,
    height: Float,
    fontSize: Float,
    color: Color,
    scale: Float,
    mono: Boolean = false,
    bold: Boolean = false,
    center: Boolean = false,
    glow: Boolean = false
) {
    Box(
        modifier = Modifier
            .offset(
                x = (x * scale).dp,
                y = (y * scale).dp
            )
            .size(
                width = (width * scale).dp,
                height = (height * scale).dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = value,
            color = color,
            fontSize = (fontSize * scale).sp,
            fontFamily = if (mono)
                FontFamily.Monospace
            else
                FontFamily.SansSerif,
            fontWeight = if (bold)
                FontWeight.ExtraBold
            else
                FontWeight.Normal,
            textAlign = if (center)
                TextAlign.Center
            else
                TextAlign.Start,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(
                shadow = if (glow)
                    Shadow(
                        color = Neon.copy(alpha = .75f),
                        offset = Offset.Zero,
                        blurRadius = 20f * scale
                    )
                else null
            )
        )
    }
}

// ------------------------------------------------
// REMOTE LOGO
// ------------------------------------------------

@Composable
private fun RemoteLogo(modifier: Modifier = Modifier) {

    Canvas(modifier) {

        val sx = size.width / 390f
        val sy = size.height / 410f

        fun p(x: Float, y: Float) =
            Offset(x * sx, y * sy)

        val c = p(195f, 205f)
        val radius = 180f * sx
        val thickness = 29f * sx

        // Green glow
        drawArc(
            color = Neon.copy(alpha = .16f),
            startAngle = -140f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = Offset(
                c.x - radius,
                c.y - radius
            ),
            size = Size(radius * 2, radius * 2),
            style = Stroke(
                width = thickness + 25f * sx,
                cap = StrokeCap.Butt
            )
        )

        // Upper outer arc
        drawArc(
            color = Neon,
            startAngle = -140f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = Offset(
                c.x - radius,
                c.y - radius
            ),
            size = Size(radius * 2, radius * 2),
            style = Stroke(thickness)
        )

        // Upper inner arc
        val innerRadius = 145f * sx

        drawArc(
            color = Neon.copy(alpha = .15f),
            startAngle = -130f,
            sweepAngle = 80f,
            useCenter = false,
            topLeft = Offset(
                c.x - innerRadius,
                c.y - innerRadius
            ),
            size = Size(
                innerRadius * 2,
                innerRadius * 2
            ),
            style = Stroke(thickness + 18f * sx)
        )

        drawArc(
            color = Neon,
            startAngle = -130f,
            sweepAngle = 80f,
            useCenter = false,
            topLeft = Offset(
                c.x - innerRadius,
                c.y - innerRadius
            ),
            size = Size(
                innerRadius * 2,
                innerRadius * 2
            ),
            style = Stroke(thickness)
        )

        // Main circular C-shaped ring
        drawArc(
            color = Neon.copy(alpha = .16f),
            startAngle = -42f,
            sweepAngle = 264f,
            useCenter = false,
            topLeft = Offset(
                c.x - radius,
                c.y - radius
            ),
            size = Size(radius * 2, radius * 2),
            style = Stroke(
                thickness + 24f * sx
            )
        )

        drawArc(
            color = Neon,
            startAngle = -42f,
            sweepAngle = 264f,
            useCenter = false,
            topLeft = Offset(
                c.x - radius,
                c.y - radius
            ),
            size = Size(radius * 2, radius * 2),
            style = Stroke(
                thickness,
                cap = StrokeCap.Butt
            )
        )

        // Remote controller
        val rw = 88f * sx
        val rh = 198f * sy

        val left = c.x - rw / 2
        val top = c.y - rh / 2 + 8f * sy

        drawRoundRect(
            color = Color.Black,
            topLeft = Offset(left, top),
            size = Size(rw, rh),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                15f * sx
            )
        )

        drawRoundRect(
            color = Neon,
            topLeft = Offset(left, top),
            size = Size(rw, rh),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                15f * sx
            ),
            style = Stroke(3f * sx)
        )

        // Red power indicator
        drawCircle(
            Color(0xFFFF3030),
            radius = 8f * sx,
            center = p(195f, 145f)
        )

        // D-pad
        val dp = p(195f, 202f)

        drawCircle(
            Neon,
            radius = 21f * sx,
            center = dp,
            style = Stroke(8f * sx)
        )

        drawCircle(
            Neon,
            radius = 8f * sx,
            center = dp
        )

        // Four directional arrows
        val directions = listOf(
            0f to -1f,
            0f to 1f,
            -1f to 0f,
            1f to 0f
        )

        directions.forEach { (dx, dy) ->

            val path = Path().apply {
                moveTo(
                    dp.x + dx * 30f * sx,
                    dp.y + dy * 30f * sy
                )

                lineTo(
                    dp.x + (dy * 7f + dx * 20f) * sx,
                    dp.y + (dx * 7f + dy * 20f) * sy
                )

                lineTo(
                    dp.x + (-dy * 7f + dx * 20f) * sx,
                    dp.y + (-dx * 7f + dy * 20f) * sy
                )

                close()
            }

            drawPath(path, Neon)
        }

        // Four remote buttons
        listOf(-19f, 19f).forEach { dx ->

            listOf(112f, 134f).forEach { dy ->

                drawRoundRect(
                    color = Neon,
                    topLeft = p(
                        195f + dx - 11f,
                        145f + dy - 8f
                    ),
                    size = Size(
                        22f * sx,
                        13f * sy
                    ),
                    cornerRadius =
                        androidx.compose.ui.geometry.CornerRadius(
                            7f * sx
                        )
                )
            }
        }
    }
}

// ------------------------------------------------
// CONNECTION CARDS
// ------------------------------------------------

private enum class ConnectionType {
    WIFI, GLOBE
}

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

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp * scale))
            .clickable { onClick() }
    ) {

        // Card background, glass reflection and border
        Canvas(Modifier.fillMaxSize()) {

            val w = size.width
            val h = size.height

            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF0B2417),
                        Color(0xFF03130A),
                        Color(0xFF0A2013)
                    )
                ),
                cornerRadius =
                    androidx.compose.ui.geometry.CornerRadius(
                        16f * scale
                    )
            )

            // Header background
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF14301F),
                        Color(0xFF06170D)
                    ),
                    endY = 52f * scale
                ),
                size = Size(w, 52f * scale)
            )

            // Diagonal glass reflection
            val glass = Path().apply {
                moveTo(w * .30f, 52f * scale)
                lineTo(w * .59f, 52f * scale)
                lineTo(w * .28f, h)
                lineTo(0f, h)
                close()
            }

            drawPath(
                glass,
                Color.White.copy(alpha = .055f)
            )

            val glass2 = Path().apply {
                moveTo(w * .78f, 52f * scale)
                lineTo(w * .88f, 52f * scale)
                lineTo(w * .58f, h)
                lineTo(w * .48f, h)
                close()
            }

            drawPath(
                glass2,
                Color.White.copy(alpha = .04f)
            )

            // Header separator
            drawLine(
                color = Neon.copy(alpha = .55f),
                start = Offset(0f, 52f * scale),
                end = Offset(w, 52f * scale),
                strokeWidth = 1f * scale
            )

            // Outer green border
            drawRoundRect(
                color = Neon.copy(alpha = .8f),
                cornerRadius =
                    androidx.compose.ui.geometry.CornerRadius(
                        16f * scale
                    ),
                style = Stroke(1.5f * scale)
            )
        }

        // Header control dots
        Row(
            modifier = Modifier
                .offset(
                    x = (20f * scale).dp,
                    y = (19f * scale).dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(
                Color(0xFFFF3B30),
                Color(0xFFFFB300),
                Neon
            ).forEachIndexed { index, color ->

                Box(
                    Modifier
                        .size(19f.dp * scale)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(color)
                )

                if (index != 2) {
                    Spacer(
                        Modifier.width(15f.dp * scale)
                    )
                }
            }
        }

        // Terminal path
        DesignText(
            path,
            385f, 12f, 210f, 32f,
            20f, Gray, scale,
            mono = true,
            bold = true,
            center = false
        )

        // Icon background
        Box(
            modifier = Modifier
                .offset(
                    x = (25f * scale).dp,
                    y = (82f * scale).dp
                )
                .size(98f.dp * scale)
                .clip(RoundedCornerShape(14f.dp * scale))
                .background(Color(0xFF062B16)),
            contentAlignment = Alignment.Center
        ) {

            Canvas(Modifier.fillMaxSize()) {
                drawRoundRect(
                    color = Neon.copy(alpha = .7f),
                    cornerRadius =
                        androidx.compose.ui.geometry.CornerRadius(
                            14f * scale
                        ),
                    style = Stroke(1.5f * scale)
                )
            }

            when (type) {
                ConnectionType.WIFI -> WifiIcon(scale)
                ConnectionType.GLOBE -> GlobeIcon(scale)
            }
        }

        // Card title
        DesignText(
            title,
            146f, 78f, 325f, 52f,
            43f, Neon, scale,
            bold = true
        )

        // Card subtitle
        DesignText(
            subtitle,
            147f, 134f, 400f, 35f,
            20f, Gray, scale,
            mono = true,
            bold = true
        )

        // OK status
        DesignText(
            "[OK]",
            478f, 89f, 120f, 47f,
            36f, Neon, scale,
            mono = true,
            bold = true,
            center = true
        )
    }
}

// ------------------------------------------------
// WIFI ICON
// ------------------------------------------------

@Composable
private fun WifiIcon(scale: Float) {

    Canvas(
        Modifier.size(64f.dp * scale)
    ) {

        val c = Offset(
            center.x,
            size.height * .82f
        )

        listOf(.95f, .68f, .42f).forEach { factor ->

            val r = size.minDimension * factor / 1.4f

            drawArc(
                color = Neon,
                startAngle = -140f,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = Offset(
                    c.x - r,
                    c.y - r
                ),
                size = Size(r * 2, r * 2),
                style = Stroke(
                    width = 5f * scale,
                    cap = StrokeCap.Round
                )
            )
        }

        drawCircle(
            color = Neon,
            radius = 6f * scale,
            center = c
        )
    }
}

// ------------------------------------------------
// GLOBE ICON
// ------------------------------------------------

@Composable
private fun GlobeIcon(scale: Float) {

    Canvas(
        Modifier.size(68f.dp * scale)
    ) {

        val r = size.minDimension / 2 - 3f * scale

        val stroke = Stroke(
            width = 3.5f * scale
        )

        // Outer globe
        drawCircle(
            color = Neon,
            radius = r,
            center = center,
            style = stroke
        )

        // Vertical longitude
        drawOval(
            color = Neon,
            topLeft = Offset(
                center.x - r * .45f,
                center.y - r
            ),
            size = Size(
                r * .9f,
                r * 2
            ),
            style = stroke
        )

        // Horizontal latitude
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
            strokeWidth = 3.5f * scale
        )
    }
}

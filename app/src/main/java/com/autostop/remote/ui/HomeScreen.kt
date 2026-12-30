package com.autostop.remote.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.autostop.remote.R

private val BgTop = Color(0xFF020704)
private val BgBottom = Color(0xFF000000)
private val Neon = Color(0xFF2DFF7A)
private val NeonSoft = Color(0xFF8CFFB8)
private val Gray = Color(0xFF9DB8A8)

@Composable
fun HomeScreen(
    onSameNet: () -> Unit = {},
    onDifNet: () -> Unit = {}
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BgTop, BgBottom)))
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Terminal header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "root@autostop:~$",
                color = Neon,
                fontSize = 15.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "./start",
                color = Color.White,
                fontSize = 15.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 22.dp)
                .height(1.5.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Neon.copy(alpha = 0.85f),
                            Neon.copy(alpha = 0.25f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Hero logo from drawable/home_logo.png
        Box(
            modifier = Modifier
                .size(196.dp)
                .shadow(
                    elevation = 24.dp,
                    shape = RoundedCornerShape(36.dp),
                    ambientColor = Neon.copy(alpha = 0.45f),
                    spotColor = Neon.copy(alpha = 0.55f)
                )
                .clip(RoundedCornerShape(36.dp))
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF0B2B18),
                            Color(0xFF030D07)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    color = Neon.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(36.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.home_logo),
                contentDescription = "AutoStop logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp)
            )
        }

        Spacer(Modifier.height(18.dp))

        Text(
            text = "AutoStop_",
            color = Neon,
            fontSize = 36.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(
                shadow = Shadow(
                    color = Neon.copy(alpha = 0.65f),
                    offset = Offset.Zero,
                    blurRadius = 22f
                )
            )
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = "SELECT_CONNECTION_MODE",
            color = Gray,
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.height(26.dp))

        // SameNet clear-coat card
        GlossConnectionCard(
            path = "~/samenet",
            title = "SameNet",
            subtitle = "SAME_WIFI  //  NO_ACCOUNT",
            badge = "LAN",
            type = ConnectionType.WIFI,
            onClick = onSameNet
        )

        Spacer(Modifier.height(16.dp))

        // DifNet clear-coat card
        GlossConnectionCard(
            path = "~/difnet",
            title = "DifNet",
            subtitle = "CROSS_NETWORK  //  INTERNET",
            badge = "CLOUD",
            type = ConnectionType.GLOBE,
            onClick = onDifNet
        )

        Spacer(Modifier.height(12.dp))
    }
}

private enum class ConnectionType { WIFI, GLOBE }

@Composable
private fun GlossConnectionCard(
    path: String,
    title: String,
    subtitle: String,
    badge: String,
    type: ConnectionType,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val shape = RoundedCornerShape(20.dp)
    val headerHeight = 36.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (pressed) 6.dp else 16.dp,
                shape = shape,
                ambientColor = Neon.copy(alpha = 0.35f),
                spotColor = Neon.copy(alpha = 0.45f)
            )
            .clip(shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
    ) {
        // Base dark surface + automotive clear-coat specular layers
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val headerPx = headerHeight.toPx()

            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = if (pressed) {
                        listOf(Color(0xFF0E331F), Color(0xFF05180E), Color(0xFF0B2718))
                    } else {
                        listOf(Color(0xFF0C2A19), Color(0xFF031209), Color(0xFF092214))
                    },
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                ),
                cornerRadius = CornerRadius(20.dp.toPx())
            )

            // Top header bar tint
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF193C28), Color(0xFF081C11)),
                    endY = headerPx
                ),
                size = Size(w, headerPx)
            )

            // Primary diagonal clear-coat reflection (car wax / lacquer highlight)
            val mainCoat = Path().apply {
                moveTo(w * 0.06f, 0f)
                lineTo(w * 0.44f, 0f)
                lineTo(w * 0.16f, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = mainCoat,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (pressed) 0.18f else 0.24f),
                        NeonSoft.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w * 0.45f, h)
                )
            )

            // Secondary thin specular streak
            val streak = Path().apply {
                moveTo(w * 0.50f, 0f)
                lineTo(w * 0.57f, 0f)
                lineTo(w * 0.30f, h)
                lineTo(w * 0.23f, h)
                close()
            }
            drawPath(streak, Color.White.copy(alpha = 0.09f))

            // Top rim highlight inside the clear coat
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.42f),
                        Neon.copy(alpha = 0.30f),
                        Color.Transparent
                    )
                ),
                start = Offset(20.dp.toPx(), 1.5.dp.toPx()),
                end = Offset(w - 20.dp.toPx(), 1.5.dp.toPx()),
                strokeWidth = 2f
            )

            // Header divider
            drawLine(
                color = Neon.copy(alpha = 0.35f),
                start = Offset(0f, headerPx),
                end = Offset(w, headerPx),
                strokeWidth = 1f
            )

            // Outer neon border
            drawRoundRect(
                color = if (pressed) NeonSoft else Neon.copy(alpha = 0.72f),
                cornerRadius = CornerRadius(20.dp.toPx()),
                style = Stroke(width = if (pressed) 2.2f else 1.5f)
            )
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            // Window dots + path
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(headerHeight)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(9.dp).clip(CircleShape).background(Color(0xFFFF453A)))
                Spacer(Modifier.width(6.dp))
                Box(Modifier.size(9.dp).clip(CircleShape).background(Color(0xFFFFD60A)))
                Spacer(Modifier.width(6.dp))
                Box(Modifier.size(9.dp).clip(CircleShape).background(Neon))
                Spacer(Modifier.weight(1f))
                Text(
                    text = path,
                    color = Gray,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
            }

            // Card content
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF14462A), Color(0xFF061B10))
                            )
                        )
                        .border(1.dp, Neon.copy(alpha = 0.55f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    when (type) {
                        ConnectionType.WIFI -> WifiIcon()
                        ConnectionType.GLOBE -> GlobeIcon()
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = Neon,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        color = Gray,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Neon.copy(alpha = 0.14f))
                        .border(1.dp, Neon.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = badge,
                        color = NeonSoft,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun WifiIcon() {
    Canvas(Modifier.size(32.dp)) {
        val c = Offset(center.x, size.height * 0.84f)
        listOf(0.95f, 0.68f, 0.42f).forEach { factor ->
            val r = size.minDimension * factor / 1.35f
            drawArc(
                color = Neon,
                startAngle = -140f,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = Offset(c.x - r, c.y - r),
                size = Size(r * 2, r * 2),
                style = Stroke(width = 3.2f, cap = StrokeCap.Round)
            )
        }
        drawCircle(color = Neon, radius = 3.6f, center = c)
    }
}

@Composable
private fun GlobeIcon() {
    Canvas(Modifier.size(32.dp)) {
        val r = size.minDimension / 2f - 2.5f
        val stroke = Stroke(width = 2.4f)
        drawCircle(color = Neon, radius = r, center = center, style = stroke)
        drawOval(
            color = Neon,
            topLeft = Offset(center.x - r * 0.45f, center.y - r),
            size = Size(r * 0.9f, r * 2f),
            style = stroke
        )
        drawLine(
            color = Neon,
            start = Offset(center.x - r, center.y),
            end = Offset(center.x + r, center.y),
            strokeWidth = 2.4f
        )
    }
}

package com.autostop.remote.operator

import android.content.Context
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

private object OpColors {
    val Bg = Color(0xFF010605)
    val Green = Color(0xFF39FF8C)
    val LightGreen = Color(0xFF96FFC3)
    val Dim = Color(0xFF5A9E78)
    val GlassFill = Color(0xFF031910).copy(alpha = 0.52f)
    val BubbleFill = Color(0xFF062918).copy(alpha = 0.88f)
}

private data class ChatEntry(
    val isOperator: Boolean,
    val text: String,
    val time: String
)

private enum class AccessStage { CONNECTING, ESTABLISHING, GRANTED }

@Composable
fun OperatorVictimScreen(
    operatorName: String = "OPERATOR",
    onSecretExit: () -> Unit
) {
    val context = LocalContext.current
    val supportsApi31Blur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    // Block hardware/gesture back button
    BackHandler(enabled = true) {}

    // Secret 4-corner sequence: TL (0) -> TR (1) -> BR (2) -> BL (3)
    var cornerStep by remember { mutableIntStateOf(0) }
    var lastCornerMs by remember { mutableLongStateOf(0L) }
    fun onCornerTap(index: Int) {
        val now = System.currentTimeMillis()
        if (now - lastCornerMs > 4000L) cornerStep = 0
        lastCornerMs = now
        if (index == cornerStep) {
            cornerStep++
            if (cornerStep == 4) {
                cornerStep = 0
                onSecretExit()
            }
        } else {
            cornerStep = if (index == 0) 1 else 0
        }
    }

    val profile = remember { OperatorDeviceHelper.collectProfile(context) }

    var elapsedMs by remember { mutableLongStateOf(0L) }
    var sequenceStarted by remember { mutableStateOf(false) }
    var initialGlitchActive by remember { mutableStateOf(true) }
    var periodicGlitchActive by remember { mutableStateOf(false) }
    var hudAlpha by remember { mutableStateOf(0f) }
    var accessStage by remember { mutableStateOf(AccessStage.CONNECTING) }
    var typingVisible by remember { mutableStateOf(false) }
    var blackoutOn by remember { mutableStateOf(false) }
    var revealed by remember { mutableStateOf(false) }
    var revealTypedCount by remember { mutableIntStateOf(0) }
    var cursorVisible by remember { mutableStateOf(true) }

    val logs = remember { mutableStateListOf<ChatEntry>() }
    val listState = rememberLazyListState()

    fun nowHhMm(): String =
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

    fun appendSystemLine(line: String) {
        logs.add(ChatEntry(isOperator = false, text = line, time = nowHhMm()))
    }

    // Send one-time status to Admin on start
    LaunchedEffect(Unit) {
        OperatorBridge.send(
            OperatorMessage.Status(
                model = profile.model,
                battery = profile.batteryPercent,
                android = profile.androidRelease,
                wifi = profile.wifiName,
                ip = profile.localIp
            )
        )
    }

    // Sequence runner
    suspend fun runStartSequence() {
        sequenceStarted = true
        revealed = false
        blackoutOn = false
        logs.clear()
        accessStage = AccessStage.CONNECTING

        // 0-1s: heavy glitch + 200ms vibration
        initialGlitchActive = true
        hudAlpha = 0.05f
        OperatorDeviceHelper.vibrate(context, 200L)
        delay(1000L)
        initialGlitchActive = false

        // 1-3s: fade in globe & map, ACCESS CONNECTING
        val steps = 20
        for (i in 1..steps) {
            hudAlpha = i / steps.toFloat()
            delay(100L)
        }

        accessStage = AccessStage.ESTABLISHING
        val seqLines = listOf(
            "> handshake ............ OK",
            "> session established .. OK",
            "> device profile synced",
            "MODEL   : ${profile.model}",
            "ANDROID : ${profile.androidRelease}",
            "BATTERY : ${if (profile.batteryPercent >= 0) "${profile.batteryPercent}%" else "N/A"}",
            "NETWORK : ${profile.wifiName}",
            "IP      : ${profile.localIp}"
        )
        for (line in seqLines) {
            appendSystemLine(line)
            delay(260L)
        }

        // 300ms vibration on ACCESS GRANTED
        accessStage = AccessStage.GRANTED
        OperatorDeviceHelper.vibrate(context, 300L)
        appendSystemLine("> awaiting operator input_")
    }

    // Listen for incoming SameNet protocol messages
    DisposableEffect(Unit) {
        val listener: (OperatorMessage) -> Unit = { msg ->
            when (msg) {
                OperatorMessage.Start -> sequenceStarted = !sequenceStarted
                is OperatorMessage.Typing -> typingVisible = msg.on
                is OperatorMessage.Msg -> {
                    logs.add(ChatEntry(isOperator = true, text = msg.text, time = nowHhMm()))
                }
                OperatorMessage.Glitch -> {
                    periodicGlitchActive = true
                    OperatorDeviceHelper.vibrate(context, 200L)
                }
                is OperatorMessage.Blackout -> blackoutOn = msg.on
                OperatorMessage.Reveal -> revealed = true
                OperatorMessage.Stop -> onSecretExit()
                is OperatorMessage.Status -> Unit
            }
        }
        OperatorBridge.addListener(listener)
        onDispose { OperatorBridge.removeListener(listener) }
    }

    LaunchedEffect(sequenceStarted) {
        if (sequenceStarted) runStartSequence()
    }

    // Trigger initial sequence automatically on mount
    LaunchedEffect(Unit) {
        if (!sequenceStarted) runStartSequence()
    }

    // Periodic light glitch (every 8-15s for 150ms)
    LaunchedEffect(Unit) {
        while (true) {
            val waitMs = 8000L + ((System.nanoTime() and 0x7FFF) % 7000L)
            delay(waitMs)
            periodicGlitchActive = true
            delay(150L)
            periodicGlitchActive = false
        }
    }

    // Blinking cursor
    LaunchedEffect(Unit) {
        while (true) {
            delay(530L)
            cursorVisible = !cursorVisible
        }
    }

    // Auto-scroll chat
    LaunchedEffect(logs.size, typingVisible) {
        if (logs.isNotEmpty()) {
            listState.animateScrollToItem(logs.lastIndex)
        }
    }

    // Reveal typewriter + confetti
    LaunchedEffect(revealed) {
        if (revealed) {
            val target = "PRANK ছিল 😎"
            revealTypedCount = 0
            for (i in 1..target.length) {
                revealTypedCount = i
                delay(70L)
            }
        }
    }

    // 30fps-capped clock for stars, globe, rain, confetti
    LaunchedEffect(Unit) {
        var lastEmit = 0L
        while (true) {
            withFrameMillis { frameMs ->
                if (frameMs - lastEmit >= 33L) {
                    lastEmit = frameMs
                    elapsedMs = frameMs
                }
            }
        }
    }

    val isGlitching = initialGlitchActive || periodicGlitchActive

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OpColors.Bg)
            .offset {
                if (isGlitching) {
                    val dx = (((elapsedMs / 35L) % 5L) - 2L).toInt() * 7
                    val dy = (((elapsedMs / 50L) % 3L) - 1L).toInt() * 4
                    IntOffset(dx, dy)
                } else IntOffset.Zero
            }
    ) {
        // 3-layer parallax starfield (no 0/1 in background)
        ParallaxStarBackground(timeMs = elapsedMs, modifier = Modifier.fillMaxSize())

        // 4-part Landscape HUD
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp)
                .alpha(hudAlpha),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.54f),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 1. Top-left: 3D dotted globe
                HudGlassPanel(
                    tag = "GLOBE_3D",
                    modifier = Modifier
                        .weight(0.46f)
                        .fillMaxHeight()
                ) {
                    DottedGlobeCanvas(
                        timeMs = elapsedMs,
                        supportsApi31Blur = supportsApi31Blur,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // 2. Top-right: Flat world map + Bangladesh ripple node
                HudGlassPanel(
                    tag = "WORLD_MAP",
                    modifier = Modifier
                        .weight(0.54f)
                        .fillMaxHeight()
                ) {
                    FlatWorldMapCanvas(
                        timeMs = elapsedMs,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.46f),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 3. Bottom-left: ACCESS panel with 0/1 rain behind box
                HudGlassPanel(
                    tag = "ACCESS",
                    modifier = Modifier
                        .weight(0.36f)
                        .fillMaxHeight()
                ) {
                    AccessRainPanelContent(
                        stage = accessStage,
                        timeMs = elapsedMs,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // 4. Bottom-right: Chat terminal
                HudGlassPanel(
                    tag = "// OPERATOR_CHANNEL",
                    modifier = Modifier
                        .weight(0.64f)
                        .fillMaxHeight()
                ) {
                    OperatorChatContent(
                        logs = logs,
                        typingVisible = typingVisible,
                        cursorVisible = cursorVisible,
                        timeMs = elapsedMs,
                        listState = listState,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // Glitch RGB-split horizontal slices
        if (isGlitching) {
            GlitchSliceOverlay(timeMs = elapsedMs, modifier = Modifier.fillMaxSize())
        }

        // Blackout overlay
        if (blackoutOn && !revealed) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            )
        }

        // Reveal screen + Canvas confetti
        if (revealed) {
            RevealConfettiOverlay(
                typedCount = revealTypedCount,
                operatorName = operatorName,
                timeMs = elapsedMs,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Secret 4-corner exit tap zones (TL=0, TR=1, BR=2, BL=3)
        val cornerSize = 68.dp
        val noRipple = remember { MutableInteractionSource() }
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .size(cornerSize)
                .clickable(interactionSource = noRipple, indication = null) { onCornerTap(0) }
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(cornerSize)
                .clickable(interactionSource = noRipple, indication = null) { onCornerTap(1) }
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(cornerSize)
                .clickable(interactionSource = noRipple, indication = null) { onCornerTap(2) }
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .size(cornerSize)
                .clickable(interactionSource = noRipple, indication = null) { onCornerTap(3) }
        )
    }
}

@Composable
private fun HudGlassPanel(
    tag: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(OpColors.GlassFill)
            .border(BorderStroke(1.dp, OpColors.Green.copy(alpha = 0.45f)), shape)
    ) {
        content()
        // HUD corner brackets
        Canvas(modifier = Modifier.fillMaxSize()) {
            val b = 12.dp.toPx()
            val stroke = 2.dp.toPx()
            val c = OpColors.Green
            // TL
            drawLine(c, Offset(0f, 0f), Offset(b, 0f), stroke)
            drawLine(c, Offset(0f, 0f), Offset(0f, b), stroke)
            // TR
            drawLine(c, Offset(size.width, 0f), Offset(size.width - b, 0f), stroke)
            drawLine(c, Offset(size.width, 0f), Offset(size.width, b), stroke)
            // BL
            drawLine(c, Offset(0f, size.height), Offset(b, size.height), stroke)
            drawLine(c, Offset(0f, size.height), Offset(0f, size.height - b), stroke)
            // BR
            drawLine(c, Offset(size.width, size.height), Offset(size.width - b, size.height), stroke)
            drawLine(c, Offset(size.width, size.height), Offset(size.width, size.height - b), stroke)
        }
        Text(
            text = tag,
            color = OpColors.Dim,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun ParallaxStarBackground(timeMs: Long, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val t = timeMs / 1000f
        val layers = listOf(
            Triple(0.08f, 1.2f, 0.25f), // far
            Triple(0.20f, 2.1f, 0.48f), // mid
            Triple(0.38f, 3.2f, 0.78f)  // near
        )
        layers.forEachIndexed { layerIdx, (speed, radius, alpha) ->
            for (i in 0 until 32) {
                val baseX = ((i * 197 + layerIdx * 53) % 1000) / 1000f
                val baseY = ((i * 389 + layerIdx * 97) % 1000) / 1000f
                val x = ((baseX * size.width + t * speed * 24f) % size.width)
                val y = ((baseY * size.height + t * speed * 10f) % size.height)
                drawCircle(
                    color = OpColors.LightGreen.copy(alpha = alpha),
                    radius = radius,
                    center = Offset(x, y)
                )
            }
        }
    }
}

@Composable
private fun DottedGlobeCanvas(
    timeMs: Long,
    supportsApi31Blur: Boolean,
    modifier: Modifier = Modifier
) {
    val grid = remember { WorldMapData.globeDotGrid }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // Atmosphere glow (API 31+ blur on outer ring)
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(if (supportsApi31Blur) Modifier.blur(12.dp) else Modifier)
        ) {
            val r = minOf(size.width, size.height) * 0.36f
            val c = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                color = OpColors.Green.copy(alpha = 0.22f),
                radius = r * 1.06f,
                center = c,
                style = Stroke(width = 6.dp.toPx())
            )
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = minOf(size.width, size.height) * 0.35f
            val lon0 = (timeMs / 1000f) * 0.35f

            // Back half of orbit ring 1
            drawOrbitRing(cx, cy, r * 1.24f, tiltDeg = 24f, front = false, timeMs = timeMs, hasSat = true)

            // Clip to globe sphere
            val spherePath = Path().apply {
                addOval(Rect(cx - r, cy - r, cx + r, cy + r))
            }
            val drawScope: DrawScope = this
            drawScope.clipPath(spherePath) {{
                drawScope.drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF072B1A), Color(0xFF020C07)),
                        center = Offset(cx - r * 0.35f, cy - r * 0.35f),
                        radius = r * 1.3f
                    ),
                    radius = r,
                    center = Offset(cx, cy)
                )

                // Orthographic dotted continents
                for (pt in grid) {
                    val latRad = pt.lat * (PI / 180.0)
                    val lonDiff = pt.lon * (PI / 180.0) - lon0
                    val cosLat = cos(latRad)
                    val z = cosLat * cos(lonDiff)
                    if (z <= 0.0) continue

                    val x = cx + (r * cosLat * sin(lonDiff)).toFloat()
                    val y = cy - (r * sin(latRad)).toFloat()

                    val lightFromTopLeft = ((cx - x) / r + (cy - y) / r) * 0.25f + 0.5f
                    val alpha = (z.toFloat() * (0.35f + 0.65f * lightFromTopLeft.coerceIn(0f, 1f)))
                        .coerceIn(0.08f, 1f)
                    val dotR = (1.1f + z.toFloat() * 1.8f)

                    drawScope.drawCircle(
                        color = OpColors.Green.copy(alpha = alpha),
                        radius = dotR,
                        center = Offset(x, y)
                    )
                }

                // Day-night shadow on right side
                drawScope.drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f)),
                        center = Offset(cx - r * 0.35f, cy - r * 0.25f),
                        radius = r * 1.25f
                    ),
                    radius = r * 1.1f,
                    center = Offset(cx, cy)
                )

                // Specular highlight top-left
                drawScope.drawCircle(
                    color = OpColors.LightGreen.copy(alpha = 0.28f),
                    radius = r * 0.14f,
                    center = Offset(cx - r * 0.42f, cy - r * 0.42f)
                )
            }

            // Front half of orbit ring 1 + second tilted ring
            drawOrbitRing(cx, cy, r * 1.24f, tiltDeg = 24f, front = true, timeMs = timeMs, hasSat = true)
            drawOrbitRing(cx, cy, r * 1.36f, tiltDeg = -32f, front = false, timeMs = timeMs, hasSat = false)
            drawOrbitRing(cx, cy, r * 1.36f, tiltDeg = -32f, front = true, timeMs = timeMs, hasSat = false)
        }
    }
}

private fun DrawScope.drawOrbitRing(
    cx: Float,
    cy: Float,
    rx: Float,
    tiltDeg: Float,
    front: Boolean,
    timeMs: Long,
    hasSat: Boolean
) {
    val ry = rx * 0.30f
    withTransform({
        translate(cx, cy)
        rotate(tiltDeg)
    }) {
        val start = if (front) 0f else 180f
        drawArc(
            color = OpColors.Green.copy(alpha = if (front) 0.52f else 0.16f),
            startAngle = start,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(-rx, -ry),
            size = Size(rx * 2f, ry * 2f),
            style = Stroke(width = 1.4.dp.toPx())
        )
        if (hasSat && front) {
            val angle = (timeMs / 1000f) * 1.1f
            val sx = (cos(angle) * rx).toFloat()
            val sy = (sin(angle) * ry).toFloat()
            if (sy >= 0f) {
                drawCircle(OpColors.LightGreen, radius = 3.5.dp.toPx(), center = Offset(sx, sy))
            }
        }
    }
}

@Composable
private fun FlatWorldMapCanvas(timeMs: Long, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.padding(top = 20.dp, start = 8.dp, end = 8.dp, bottom = 8.dp)) {
        val w = size.width
        val h = size.height

        fun project(lon: Float, lat: Float): Offset {
            val x = ((lon + 180f) / 360f) * w
            val y = ((90f - lat) / 180f) * h
            return Offset(x, y)
        }

        WorldMapData.continents.forEach { poly ->
            if (poly.size < 3) return@forEach
            val path = Path().apply {
                val p0 = project(poly[0].lon, poly[0].lat)
                moveTo(p0.x, p0.y)
                for (i in 1 until poly.size) {
                    val p = project(poly[i].lon, poly[i].lat)
                    lineTo(p.x, p.y)
                }
                close()
            }
            drawPath(path, color = OpColors.Green.copy(alpha = 0.16f))
            drawPath(path, color = OpColors.Green.copy(alpha = 0.85f), style = Stroke(width = 1.4f))
        }

        // Bangladesh node (lon 90, lat 24) with expanding ripple rings + white core
        val bd = project(90f, 24f)
        val phase = ((timeMs % 2000L) / 2000f)
        drawCircle(
            color = OpColors.Green.copy(alpha = (1f - phase) * 0.75f),
            radius = 4f + phase * 26f,
            center = bd,
            style = Stroke(width = 2f)
        )
        drawCircle(color = OpColors.Green.copy(alpha = 0.45f), radius = 6f, center = bd)
        drawCircle(color = Color.White, radius = 3.2f, center = bd)
    }
}

@Composable
private fun AccessRainPanelContent(
    stage: AccessStage,
    timeMs: Long,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        // 0/1 rain behind the status box
        Canvas(modifier = Modifier.fillMaxSize()) {
            val colW = 12.dp.toPx()
            val rowH = colW * 1.15f
            val cols = (size.width / colW).toInt().coerceAtLeast(1)
            val rows = (size.height / rowH).toInt().coerceAtLeast(1) + 2
            val t = timeMs / 1000f
            val bucket = (timeMs / 120L).toInt()

            for (col in 0 until cols) {
                val speed = (70f + (col * 41) % 90) * 1.6f
                val trail = 6 + (col * 7) % 6
                val head = floor(((t * speed + col * 37f) % (size.height + trail * rowH)) / rowH).toInt()
                val x = col * colW + 2f
                for (off in 0 until trail) {
                    val r = head - off
                    if (r < 0 || r >= rows) continue
                    val alpha = if (off == 0) 0.75f else (0.5f * (1f - off / trail.toFloat())).coerceAtLeast(0.05f)
                    val bit = if (((col * 31 + r * 17 + bucket) and 1) == 0) "0" else "1"
                    drawContext.canvas.nativeCanvas.drawText(
                        bit,
                        x,
                        r * rowH,
                        android.graphics.Paint().apply {
                            color = android.graphics.Color.argb((alpha * 255).toInt(), 0x39, 0xFF, 0x8C)
                            textSize = colW * 0.85f
                            typeface = android.graphics.Typeface.MONOSPACE
                            isAntiAlias = true
                        }
                    )
                }
            }
        }

        // Rounded status box in center (no rain inside)
        val label = when (stage) {
            AccessStage.CONNECTING -> "CONNECTING..."
            AccessStage.ESTABLISHING -> "ESTABLISHING SESSION"
            AccessStage.GRANTED -> "ACCESS GRANTED"
        }
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 12.dp)
                .background(OpColors.Bg.copy(alpha = 0.96f), RoundedCornerShape(8.dp))
                .border(
                    1.5.dp,
                    if (stage == AccessStage.GRANTED) OpColors.LightGreen else OpColors.Green.copy(alpha = 0.7f),
                    RoundedCornerShape(8.dp)
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = if (stage == AccessStage.GRANTED) OpColors.LightGreen else OpColors.Green,
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun OperatorChatContent(
    logs: List<ChatEntry>,
    typingVisible: Boolean,
    cursorVisible: Boolean,
    timeMs: Long,
    listState: androidx.compose.foundation.lazy.LazyListState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(top = 24.dp, start = 10.dp, end = 10.dp, bottom = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(OpColors.Green.copy(alpha = 0.4f))
        )
        Spacer(modifier = Modifier.height(6.dp))

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 8.dp)
        ) {
            itemsIndexed(logs) { idx, entry ->
                val isOlder = idx < logs.size - 3
                if (!entry.isOperator) {
                    val txt = if (entry.text.endsWith("_") && !cursorVisible) {
                        entry.text.dropLast(1) + " "
                    } else entry.text
                    Text(
                        text = txt,
                        color = OpColors.Dim.copy(alpha = if (isOlder) 0.55f else 0.92f),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp
                    )
                } else {
                    val scaleAnim = remember { Animatable(0.95f) }
                    val alphaAnim = remember { Animatable(0f) }
                    LaunchedEffect(idx) {
                        OperatorDeviceHelper.vibrate(listState.layoutInfo.visibleItemsInfo.firstOrNull()?.let { null } ?: run {
                            // no-op fallback
                            return@LaunchedEffect
                        }, 80L)
                    }
                    LaunchedEffect(entry) {
                        OperatorDeviceHelper.playShortBeep()
                        scaleAnim.animateTo(1f, tween(300))
                    }
                    LaunchedEffect(entry) {
                        alphaAnim.animateTo(1f, tween(300))
                    }
                    val bubbleAlpha = alphaAnim.value * (if (isOlder) 0.55f else 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.86f)
                            .alpha(bubbleAlpha)
                            .background(OpColors.BubbleFill, RoundedCornerShape(8.dp))
                            .border(1.dp, OpColors.Green.copy(alpha = 0.75f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Column {
                            Text(
                                text = "OPERATOR",
                                color = OpColors.LightGreen,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = entry.text,
                                color = OpColors.LightGreen,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 14.sp
                            )
                            Text(
                                text = entry.time,
                                color = OpColors.Dim,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                modifier = Modifier.align(Alignment.End)
                            )
                        }
                    }
                }
            }

            if (typingVisible) {
                item(key = "typing_dots") {
                    Row(
                        modifier = Modifier
                            .background(OpColors.BubbleFill, RoundedCornerShape(8.dp))
                            .border(1.dp, OpColors.Green.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (d in 0..2) {
                            val jump = sin((timeMs / 160f) + d * 1.1f) * 4f
                            Box(
                                modifier = Modifier
                                    .offset(y = jump.dp)
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(OpColors.Green)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlitchSliceOverlay(timeMs: Long, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val seed = (timeMs / 40L).toInt()
        for (i in 0 until 7) {
            val y = (((i * 173 + seed * 97) % 1000) / 1000f) * size.height
            val h = 6f + ((i * 29 + seed) % 18)
            val dx = (((i * 61 + seed * 131) % 80) - 40) * 1.5f
            val color = if (i % 2 == 0) Color(0xFFFF2828).copy(alpha = 0.25f) else OpColors.Green.copy(alpha = 0.25f)
            drawRect(color = color, topLeft = Offset(dx, y), size = Size(size.width, h))
        }
    }
}

@Composable
private fun RevealConfettiOverlay(
    typedCount: Int,
    operatorName: String,
    timeMs: Long,
    modifier: Modifier = Modifier
) {
    val headline = "PRANK ছিল 😎".take(typedCount.coerceIn(0, "PRANK ছিল 😎".length))
    val palette = listOf(OpColors.Green, OpColors.LightGreen, Color(0xFF38BDF8), Color(0xFFFACC15), Color(0xFFF472B6))

    Box(
        modifier = modifier.background(OpColors.Bg.copy(alpha = 0.96f)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val t = timeMs / 1000f
            for (i in 0 until 65) {
                val x = ((i * 149 + sin(t + i) * 35f) % size.width).let { if (it < 0) it + size.width else it }
                val y = ((t * (95f + (i % 7) * 24f) + i * 57f) % size.height)
                drawRoundRect(
                    color = palette[i % palette.size],
                    topLeft = Offset(x, y),
                    size = Size(10f, 6f),
                    cornerRadius = CornerRadius(2f, 2f)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = headline,
                color = OpColors.LightGreen,
                fontFamily = FontFamily.Monospace,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "তোর ফোন ঠিক আছে, কিছু হয় নাই",
                color = Color.White,
                fontFamily = FontFamily.Monospace,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "পাঠিয়েছে: $operatorName",
                color = OpColors.Dim,
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp
            )
        }
    }
}
}

package com.autostop.remote.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.autostop.remote.ui.theme.FeltColors
import com.autostop.remote.ui.theme.FeltShapes

@Composable
fun FeltButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = FeltColors.AccentSky,
    textColor: Color? = null,
    enabled: Boolean = true,
    fillWidth: Boolean = true,
    bold: Boolean = false,
    @Suppress("UNUSED_PARAMETER") contentPaddingH: Int = 16,
    @Suppress("UNUSED_PARAMETER") contentPaddingV: Int = 8,
    @Suppress("UNUSED_PARAMETER") textSize: Int = 15,
) {
    var pressed by remember { mutableStateOf(false) }

    val scale = if (pressed) 0.96f else 1f
    val shadowElev = if (pressed) 2.dp else 6.dp
    val alpha = if (enabled) 1f else 0.5f
    val effectiveTextColor = textColor ?: autoTextColor(color)

    Box(
        modifier = modifier
            .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
            .heightIn(min = 56.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            }
            .pointerInput(enabled) {
                if (enabled) {
                    detectTapGestures(
                        onPress = {
                            pressed = true
                            tryAwaitRelease()
                            pressed = false
                        },
                        onTap = { onClick() },
                    )
                }
            },
    ) {
        // Soft outer cushion shadow
        Box(
            modifier = Modifier
                .matchParentSize()
                .shadow(
                    elevation = shadowElev,
                    shape = FeltShapes.Pill,
                    ambientColor = FeltColors.ShadowTint.copy(alpha = 0.30f),
                    spotColor = FeltColors.ShadowTint.copy(alpha = 0.40f),
                ),
        )

        // Puffy fabric surface
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(color, FeltShapes.Pill)
                .border(
                    width = 1.dp,
                    color = FeltColors.Thread.copy(alpha = 0.42f),
                    shape = FeltShapes.Pill,
                ),
            contentAlignment = Alignment.Center,
        ) {
            // Lightweight fuzzy fabric texture.
            // All fiber positions are deterministic; no bitmap is used.
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .drawBehind {
                        val w = size.width
                        val h = size.height

                        // Soft highlight across the upper fabric surface
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.13f),
                            style = Stroke(width = 1.dp.toPx()),
                        )

                        // Fine fibers along the upper and lower edges
                        val count = (w / 9.dp.toPx()).toInt().coerceIn(12, 90)

                        for (i in 0 until count) {
                            val x = w * (i + 1f) / (count + 1f)
                            val variation = ((i * 37) % 9 - 4).toFloat()
                            val fiberColor = if (i % 3 == 0) {
                                Color.White.copy(alpha = 0.24f)
                            } else {
                                FeltColors.ThreadLight.copy(alpha = 0.25f)
                            }

                            drawLine(
                                color = fiberColor,
                                start = androidx.compose.ui.geometry.Offset(
                                    x + variation,
                                    2.dp.toPx()
                                ),
                                end = androidx.compose.ui.geometry.Offset(
                                    x + variation + 1.2.dp.toPx(),
                                    5.dp.toPx()
                                ),
                                strokeWidth = 0.65.dp.toPx(),
                            )

                            drawLine(
                                color = FeltColors.Thread.copy(alpha = 0.16f),
                                start = androidx.compose.ui.geometry.Offset(
                                    x - variation,
                                    h - 2.dp.toPx()
                                ),
                                end = androidx.compose.ui.geometry.Offset(
                                    x - variation - 1.dp.toPx(),
                                    h - 5.dp.toPx()
                                ),
                                strokeWidth = 0.65.dp.toPx(),
                            )
                        }

                        // Tiny fibers on both side edges
                        val sideCount = (h / 7.dp.toPx()).toInt().coerceIn(5, 12)

                        for (i in 0 until sideCount) {
                            val y = h * (i + 1f) / (sideCount + 1f)

                            drawLine(
                                color = Color.White.copy(alpha = 0.20f),
                                start = androidx.compose.ui.geometry.Offset(
                                    2.dp.toPx(), y
                                ),
                                end = androidx.compose.ui.geometry.Offset(
                                    5.dp.toPx(), y - 1.dp.toPx()
                                ),
                                strokeWidth = 0.6.dp.toPx(),
                            )

                            drawLine(
                                color = FeltColors.ThreadLight.copy(alpha = 0.22f),
                                start = androidx.compose.ui.geometry.Offset(
                                    w - 2.dp.toPx(), y
                                ),
                                end = androidx.compose.ui.geometry.Offset(
                                    w - 5.dp.toPx(), y + 1.dp.toPx()
                                ),
                                strokeWidth = 0.6.dp.toPx(),
                            )
                        }
                    }
            )

            Text(
                text = text,
                color = effectiveTextColor,
                fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
    }
}

private fun autoTextColor(bg: Color): Color {
    val luminance = 0.299f * bg.red + 0.587f * bg.green + 0.114f * bg.blue
    return if (luminance > 0.5f) FeltColors.DeepNavy else Color.White
}

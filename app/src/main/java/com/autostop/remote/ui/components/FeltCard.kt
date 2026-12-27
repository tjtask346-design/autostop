package com.autostop.remote.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.autostop.remote.ui.theme.FeltColors
import com.autostop.remote.ui.theme.FeltShapes

/**
 * Feltmorphism card:
 * - Cream wool felt surface
 * - Stitched dashed border (thread accent)
 * - Soft warm ambient shadow (stacked felt layers)
 * - Instant press feedback (no animated transition)
 *
 * backgroundGradient param accepted for API compat but IGNORED —
 * all cards use uniform cream felt for visual consistency.
 */
@Composable
fun FeltCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    @Suppress("UNUSED_PARAMETER") background: Color = FeltColors.CloudWhite,
    @Suppress("UNUSED_PARAMETER") backgroundGradient: List<Color> = emptyList(),
    contentPadding: Int = 20,
    content: @Composable ColumnScope.() -> Unit,
) {
    var pressed by remember { mutableStateOf(false) }
    val scale = if (pressed) 0.98f else 1f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (onClick != null) {
                    Modifier.pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                pressed = true
                                tryAwaitRelease()
                                pressed = false
                            },
                            onTap = { onClick() },
                        )
                    }
                } else Modifier,
            ),
    ) {
        // Soft warm ambient shadow
        Box(
            modifier = Modifier
                .matchParentSize()
                .shadow(
                    elevation = 6.dp,
                    shape = FeltShapes.Card,
                    ambientColor = FeltColors.ShadowTint.copy(alpha = 0.30f),
                    spotColor = FeltColors.ShadowTint.copy(alpha = 0.38f),
                ),
        )
        // Cream felt surface
        Column(
            modifier = Modifier
                .background(FeltColors.CloudWhite, FeltShapes.Card)
                .drawBehind {
                    // Stitched border (running stitch)
                    drawRoundRect(
                        color = FeltColors.Thread.copy(alpha = 0.7f),
                        cornerRadius = CornerRadius(20.dp.toPx()),
                        style = Stroke(
                            width = 1.2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(
                                floatArrayOf(8f, 8f), 0f,
                            ),
                        ),
                    )
                }
                .padding(contentPadding.dp),
            content = content,
        )
    }
}

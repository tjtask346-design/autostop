package com.autostop.remote.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.autostop.remote.ui.theme.FeltColors
import com.autostop.remote.ui.theme.FeltShapes

/**
 * Feltmorphism button:
 * - Consistent 56dp min height everywhere (chunky tactile)
 * - 15sp text (uniform across app)
 * - Instant press feedback (no animation)
 * - Auto text color based on background luminance
 * - textSize/contentPadding params kept for API compat (ignored)
 */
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
        // Warm felt shadow
        Box(
            modifier = Modifier
                .matchParentSize()
                .shadow(
                    elevation = shadowElev,
                    shape = FeltShapes.Pill,
                    ambientColor = FeltColors.ShadowTint.copy(alpha = 0.35f),
                    spotColor = FeltColors.ShadowTint.copy(alpha = 0.45f),
                ),
        )
        // Felt surface (fills 56dp height)
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(color, FeltShapes.Pill)
                .border(
                    width = 1.2.dp,
                    color = FeltColors.Thread.copy(alpha = 0.45f),
                    shape = FeltShapes.Pill,
                )
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                color = effectiveTextColor,
                fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private fun autoTextColor(bg: Color): Color {
    val luminance = 0.299f * bg.red + 0.587f * bg.green + 0.114f * bg.blue
    return if (luminance > 0.5f) FeltColors.DeepNavy else Color.White
}

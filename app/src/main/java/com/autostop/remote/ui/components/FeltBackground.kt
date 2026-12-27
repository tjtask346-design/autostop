package com.autostop.remote.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.autostop.remote.ui.theme.FeltColors
import kotlin.random.Random

/**
 * Static feltmorphism background:
 * - Sky → horizon → cream vertical gradient
 * - 3 layered felt hill silhouettes at bottom
 * - Deterministic wool fiber noise overlay
 * NO animation.
 */
@Composable
fun FeltBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Sky to horizon gradient
            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.00f to FeltColors.SkyPrimary,
                        0.35f to FeltColors.SkySecondary,
                        0.62f to FeltColors.SkyTertiary,
                        1.00f to FeltColors.CloudWhite,
                    ),
                ),
            )

            val w = size.width
            val h = size.height

            // Far hills
            val farPath = Path().apply {
                moveTo(0f, h * 0.68f)
                quadraticBezierTo(w * 0.15f, h * 0.58f, w * 0.32f, h * 0.66f)
                quadraticBezierTo(w * 0.50f, h * 0.74f, w * 0.66f, h * 0.62f)
                quadraticBezierTo(w * 0.84f, h * 0.54f, w, h * 0.66f)
                lineTo(w, h); lineTo(0f, h); close()
            }
            drawPath(farPath, FeltColors.HillFar)

            // Mid hills
            val midPath = Path().apply {
                moveTo(0f, h * 0.78f)
                quadraticBezierTo(w * 0.22f, h * 0.70f, w * 0.48f, h * 0.78f)
                quadraticBezierTo(w * 0.74f, h * 0.86f, w, h * 0.76f)
                lineTo(w, h); lineTo(0f, h); close()
            }
            drawPath(midPath, FeltColors.HillMid)

            // Near hills
            val nearPath = Path().apply {
                moveTo(0f, h * 0.88f)
                quadraticBezierTo(w * 0.28f, h * 0.83f, w * 0.58f, h * 0.90f)
                quadraticBezierTo(w * 0.80f, h * 0.93f, w, h * 0.86f)
                lineTo(w, h); lineTo(0f, h); close()
            }
            drawPath(nearPath, FeltColors.HillNear)

            // Wool fiber noise (deterministic — no recomposition jitter)
            drawWoolNoise()
        }
        content()
    }
}

private fun DrawScope.drawWoolNoise() {
    val rnd = Random(42)
    repeat(800) {
        val x = rnd.nextFloat() * size.width
        val y = rnd.nextFloat() * size.height
        val isLight = rnd.nextBoolean()
        val alpha = rnd.nextFloat() * 0.03f + 0.008f
        val radius = rnd.nextFloat() * 1.6f + 0.4f
        drawCircle(
            color = if (isLight) Color.White.copy(alpha = alpha)
                    else Color.Black.copy(alpha = alpha),
            radius = radius,
            center = Offset(x, y),
        )
    }
}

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
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.autostop.remote.ui.theme.PlushColors

@Composable
fun PlushBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        PlushColors.SkyPrimary,
                        PlushColors.SkySecondary,
                        PlushColors.SkyTertiary,
                        PlushColors.CloudWhite,
                    ),
                ),
            )
            val w = size.width
            val h = size.height
            drawCloud(Offset(w * 0.02f, h * 0.10f), w * 0.60f, h * 0.16f, 0.72f)
            drawCloud(Offset(w * 0.48f, h * 0.42f), w * 0.48f, h * 0.14f, 0.52f)
            drawCloud(Offset(w * 0.10f, h * 0.74f), w * 0.55f, h * 0.15f, 0.42f)
        }
        content()
    }
}

private fun DrawScope.drawCloud(offset: Offset, w: Float, h: Float, alpha: Float) {
    val cloudColor = Color.White.copy(alpha = alpha)
    val shadowColor = PlushColors.ShadowTint.copy(alpha = alpha * 0.15f)
    drawCircle(shadowColor, radius = h * 0.42f, center = Offset(offset.x + w * 0.5f, offset.y + h * 0.65f))
    drawCircle(cloudColor, radius = h * 0.35f, center = Offset(offset.x + w * 0.25f, offset.y + h * 0.55f))
    drawCircle(cloudColor, radius = h * 0.45f, center = Offset(offset.x + w * 0.5f, offset.y + h * 0.45f))
    drawCircle(cloudColor, radius = h * 0.35f, center = Offset(offset.x + w * 0.75f, offset.y + h * 0.55f))
}

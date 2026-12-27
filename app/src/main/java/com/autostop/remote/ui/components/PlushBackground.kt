package com.autostop.remote.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.autostop.remote.ui.theme.PlushColors

@Composable
fun PlushBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "clouds")
    val cloud1X by infiniteTransition.animateFloat(
        initialValue = -100f,
        targetValue = 400f,
        animationSpec = infiniteRepeatable(
            animation = tween(45000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "cloud1",
    )
    val cloud2X by infiniteTransition.animateFloat(
        initialValue = 400f,
        targetValue = -100f,
        animationSpec = infiniteRepeatable(
            animation = tween(60000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "cloud2",
    )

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
        }
        CloudShape(
            modifier = Modifier
                .offset(x = cloud1X.dp, y = 60.dp)
                .size(280.dp, 140.dp),
            alpha = 0.75f,
        )
        CloudShape(
            modifier = Modifier
                .offset(x = cloud2X.dp, y = 320.dp)
                .size(220.dp, 110.dp),
            alpha = 0.55f,
        )
        content()
    }
}

@Composable
private fun CloudShape(modifier: Modifier, alpha: Float) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cloudColor = Color.White.copy(alpha = alpha)
        val shadowColor = PlushColors.ShadowTint.copy(alpha = alpha * 0.15f)

        drawCircle(shadowColor, radius = h * 0.42f, center = Offset(w * 0.5f, h * 0.7f))
        drawCircle(cloudColor, radius = h * 0.35f, center = Offset(w * 0.25f, h * 0.6f))
        drawCircle(cloudColor, radius = h * 0.45f, center = Offset(w * 0.5f, h * 0.5f))
        drawCircle(cloudColor, radius = h * 0.35f, center = Offset(w * 0.75f, h * 0.6f))
    }
}

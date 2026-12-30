package com.autostop.remote.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object AutoStopColors {
    val Background = Color(0xFF000000)
    val PrimaryGreen = Color(0xFF00FF59)
    val SecondaryGreen = Color(0xFF00D94F)
    val DarkGreenSurface = Color(0xFF001A0B)
    val CardBackground = Color(0xFF001006)
    val BorderGreen = Color(0xFF00E653)
    val PrimaryText = Color(0xFF00FF59)
    val SecondaryText = Color(0xFFB8DCC4)
    val WhiteText = Color(0xFFF5FFF7)
    val RedIndicator = Color(0xFFFF3030)
    val YellowIndicator = Color(0xFFFFD21F)
}

val AutoStopTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        letterSpacing = 0.5.sp,
        color = AutoStopColors.PrimaryText
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        color = AutoStopColors.PrimaryText
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        letterSpacing = 1.sp,
        color = AutoStopColors.SecondaryText
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = AutoStopColors.SecondaryText
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        letterSpacing = 0.8.sp,
        color = AutoStopColors.PrimaryText
    )
)

val AutoStopShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

private val AutoStopColorScheme = darkColorScheme(
    primary = AutoStopColors.PrimaryGreen,
    onPrimary = AutoStopColors.Background,
    secondary = AutoStopColors.SecondaryGreen,
    onSecondary = AutoStopColors.Background,
    background = AutoStopColors.Background,
    onBackground = AutoStopColors.PrimaryText,
    surface = AutoStopColors.CardBackground,
    onSurface = AutoStopColors.WhiteText,
    surfaceVariant = AutoStopColors.DarkGreenSurface,
    onSurfaceVariant = AutoStopColors.SecondaryText,
    outline = AutoStopColors.BorderGreen,
    error = AutoStopColors.RedIndicator
)

@Composable
fun AutoStopTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AutoStopColorScheme,
        typography = AutoStopTypography,
        shapes = AutoStopShapes,
        content = content
    )
}

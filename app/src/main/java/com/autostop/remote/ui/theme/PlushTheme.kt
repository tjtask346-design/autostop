package com.autostop.remote.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val PlushColorScheme = lightColorScheme(
    primary = PlushColors.AccentSky,
    onPrimary = PlushColors.IceWhite,
    primaryContainer = PlushColors.SkyPrimary,
    onPrimaryContainer = PlushColors.DeepNavy,
    secondary = PlushColors.SoftLavender,
    onSecondary = PlushColors.IceWhite,
    secondaryContainer = Color(0xFFE0D5F5),
    onSecondaryContainer = PlushColors.DeepNavy,
    tertiary = PlushColors.SoftGreen,
    onTertiary = PlushColors.IceWhite,
    background = PlushColors.SkySecondary,
    onBackground = PlushColors.DeepNavy,
    surface = PlushColors.CloudWhite,
    onSurface = PlushColors.DeepNavy,
    surfaceVariant = PlushColors.SkyTertiary,
    onSurfaceVariant = PlushColors.MutedSlate,
    error = PlushColors.SoftRed,
    onError = PlushColors.IceWhite,
)

private val PlushTypography = Typography(
    headlineLarge = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold),
    headlineMedium = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
)

@Composable
fun PlushTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PlushColorScheme,
        typography = PlushTypography,
        content = content,
    )
}

package com.autostop.remote.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val FeltColorScheme = lightColorScheme(
    primary = FeltColors.AccentSky,
    onPrimary = FeltColors.DeepNavy,
    primaryContainer = FeltColors.HillMid,
    onPrimaryContainer = FeltColors.DeepNavy,
    secondary = FeltColors.SoftLavender,
    onSecondary = FeltColors.DeepNavy,
    secondaryContainer = FeltColors.SoftLavender,
    onSecondaryContainer = FeltColors.DeepNavy,
    tertiary = FeltColors.SoftYellow,
    onTertiary = FeltColors.DeepNavy,
    background = FeltColors.CloudWhite,
    onBackground = FeltColors.DeepNavy,
    surface = FeltColors.CloudWhite,
    onSurface = FeltColors.DeepNavy,
    surfaceVariant = FeltColors.IceWhite,
    onSurfaceVariant = FeltColors.MutedSlate,
    error = FeltColors.SoftRed,
    onError = FeltColors.IceWhite,
)

private val FeltTypography = Typography(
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
fun FeltTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FeltColorScheme,
        typography = FeltTypography,
        content = content,
    )
}

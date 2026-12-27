package com.autostop.remote.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Feltmorphism palette — warm, earthy, wool-felt inspired.
 * Property names preserved from FeltColors for activity compatibility.
 */
object FeltColors {
    // Sky felt gradient (top → horizon)
    val SkyPrimary = Color(0xFFB8CFE0)     // muted sky blue felt
    val SkySecondary = Color(0xFFD5DFE8)   // pale blue felt
    val SkyTertiary = Color(0xFFEAE8DA)    // cream transition

    // Felt surfaces (cream / oatmeal wool)
    val CloudWhite = Color(0xFFF2EAD3)     // cream felt (main card surface)
    val IceWhite = Color(0xFFFAF5E8)       // lighter cream (input fields)

    // Ink (text)
    val DeepNavy = Color(0xFF2E2A24)       // espresso ink (primary text)
    val MutedSlate = Color(0xFF6B6456)     // soft brown-gray (secondary text)

    // Accents
    val AccentSky = Color(0xFF88A87A)      // sage green felt (primary actions)
    val SoftLavender = Color(0xFFB5A8C9)   // muted lavender felt
    val SoftRed = Color(0xFFC76B4A)        // terracotta felt (destructive)
    val SoftGreen = Color(0xFF5D7A4E)      // moss felt (positive)
    val SoftYellow = Color(0xFFD4A147)     // warm amber felt

    // Felt landscape hills
    val HillFar = Color(0xFFC2CFA8)        // pale sage hill
    val HillMid = Color(0xFFA8BE8E)        // light sage hill
    val HillNear = Color(0xFF8FA870)       // medium sage hill

    // Thread (stitch color)
    val Thread = Color(0xFF8B7D5F)
    val ThreadLight = Color(0xFFC9BC9B)

    // Shadow tint (warm brown)
    val ShadowTint = Color(0xFF3A3428)
}

package com.autostop.remote.ui.components
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.Image
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.background

import androidx.compose.runtime.Composable
import com.autostop.remote.R

@Composable
fun MainPlushOverlay(
    onSameNetClick: () -> Unit,
    onDifNetClick: () -> Unit,
    showDebug: Boolean = false
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val screenW = maxWidth
        val screenH = maxHeight

        // Measure drawable intrinsic aspect ratios so buttons never warp
        val sameNetPainter = painterResource(id = R.drawable.samenet_card)
        val difNetPainter = painterResource(id = R.drawable.difnet_card)
        val logoPainter = painterResource(id = R.drawable.logo_as)

        val sameNetRatio = sameNetPainter.intrinsicSize.let {
            if (it.width > 0f && it.height > 0f) it.height / it.width else 0.30f
        }
        val difNetRatio = difNetPainter.intrinsicSize.let {
            if (it.width > 0f && it.height > 0f) it.height / it.width else 0.30f
        }
        val logoRatio = logoPainter.intrinsicSize.let {
            if (it.width > 0f && it.height > 0f) it.height / it.width else 0.32f
        }

        // Device-proportional dimensions
        val cardWidth = (screenW * 0.88f).coerceIn(220.dp, 540.dp)
        val sameNetHeight = (cardWidth * sameNetRatio).coerceIn(screenH * 0.08f, screenH * 0.18f)
        val difNetHeight = (cardWidth * difNetRatio).coerceIn(screenH * 0.08f, screenH * 0.18f)

        val cardLeft = (screenW - cardWidth) / 2f
        val gapY = (screenH * 0.022f).coerceIn(10.dp, 28.dp)
        val bottomMargin = (screenH * 0.075f).coerceIn(28.dp, 96.dp)

        val difNetTop = screenH - bottomMargin - difNetHeight
        val sameNetTop = difNetTop - gapY - sameNetHeight

        val logoWidth = (screenW * 0.62f).coerceIn(160.dp, 380.dp)
        val logoHeight = (logoWidth * logoRatio).coerceIn(screenH * 0.07f, screenH * 0.18f)
        val logoLeft = (screenW - logoWidth) / 2f
        val logoTop = (screenH * 0.08f).coerceIn(32.dp, 120.dp)

        // Layer 1: Full-bleed background
        Image(
            painter = painterResource(id = R.drawable.background_as),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Layer 2: SameNet PNG button (device-measured)
        Image(
            painter = sameNetPainter,
            contentDescription = "SameNet",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .offset(x = cardLeft, y = sameNetTop)
                .size(width = cardWidth, height = sameNetHeight)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onSameNetClick
                )
        )

        // Layer 3: DifNet PNG button (device-measured)
        Image(
            painter = difNetPainter,
            contentDescription = "DifNet",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .offset(x = cardLeft, y = difNetTop)
                .size(width = cardWidth, height = difNetHeight)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDifNetClick
                )
        )

        // Layer 4: Logo on top (non-clickable)
        Image(
            painter = logoPainter,
            contentDescription = "AutoStop Logo",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .offset(x = logoLeft, y = logoTop)
                .size(width = logoWidth, height = logoHeight)
        )

        val _unusedDensity = density
    }
}
@Composable
fun LocalModePlushOverlay(
    onAuthorClick: () -> Unit,
    onClientClick: () -> Unit,
    showDebug: Boolean = PlushScreenConfig.SHOW_DEBUG_BORDERS
) {
    PlushScreenBackground(backgroundResId = R.drawable.bg_samenet) {
        InvisibleHitBoxPercent(0.04f, 0.478f, 0.92f, 0.155f, onAuthorClick, "Admin Mode", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.04f, 0.648f, 0.92f, 0.155f, onClientClick, "Victim Mode", showDebugBorder = showDebug)
    }
}

@Composable
fun AuthorPlushOverlay(
    pinText: String = "",
    statusText: String = "",
    onOffClick: () -> Unit,
    onHomeClick: () -> Unit,
    showDebug: Boolean = PlushScreenConfig.SHOW_DEBUG_BORDERS
) {
    PlushScreenBackground(backgroundResId = R.drawable.sn_admin_panel) {
        if (statusText.isNotBlank()) {
            DynamicOverlayText(statusText, 0.06f, 0.18f, 0.88f, 0.07f, fontSizeSp = 15)
        }
        if (pinText.isNotBlank()) {
            DynamicOverlayText(pinText, 0.14f, 0.31f, 0.72f, 0.09f, fontSizeSp = 30)
        }
        InvisibleHitBoxPercent(
            leftFraction = 0.072f,
            topFraction = 0.486f,
            widthFraction = 0.847f,
            heightFraction = 0.163f,
            onClick = onOffClick,
            contentDescription = "OFF",
            showDebugBorder = showDebug
        )
        InvisibleHitBoxPercent(
            leftFraction = 0.086f,
            topFraction = 0.663f,
            widthFraction = 0.833f,
            heightFraction = 0.179f,
            onClick = onHomeClick,
            contentDescription = "Back to Home",
            showDebugBorder = showDebug
        )
    }
}
@Composable
fun ClientPlushOverlay(
    pin: String,
    onPinChange: (String) -> Unit,
    onStartClick: () -> Unit,
    onStopClick: () -> Unit,
    onAccessibilityClick: () -> Unit,
    onAdminClick: () -> Unit,
    onShizukuClick: () -> Unit,
    onBatteryClick: () -> Unit,
    onHomeClick: () -> Unit,
    showDebug: Boolean = PlushScreenConfig.SHOW_DEBUG_BORDERS
) {
    PlushScreenBackground(backgroundResId = R.drawable.bg_sn_victim_panel) {
        DynamicPinField(pin, onPinChange, "Admin PIN (4 digits)", 0.05f, 0.255f, 0.90f, 0.058f)
        InvisibleHitBoxPercent(0.05f, 0.323f, 0.90f, 0.068f, onStartClick, "Start Service", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.05f, 0.396f, 0.90f, 0.068f, onStopClick, "Stop Service", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.05f, 0.560f, 0.90f, 0.065f, onAccessibilityClick, "Accessibility Service", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.05f, 0.632f, 0.90f, 0.065f, onAdminClick, "Device Admin", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.05f, 0.704f, 0.90f, 0.065f, onShizukuClick, "Shizuku Permission", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.05f, 0.776f, 0.90f, 0.065f, onBatteryClick, "Disable Battery Optimization", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.05f, 0.883f, 0.90f, 0.072f, onHomeClick, "Back", showDebugBorder = showDebug)
    }
}

@Composable
fun LoginPlushOverlay(
    onSignInClick: () -> Unit,
    showDebug: Boolean = PlushScreenConfig.SHOW_DEBUG_BORDERS
) {
    PlushScreenBackground(backgroundResId = R.drawable.bg_sign_in) {
        InvisibleHitBoxPercent(0.05f, 0.525f, 0.90f, 0.115f, onSignInClick, "Sign in with Google", showDebugBorder = showDebug)
    }
}

@Composable
fun DifNetModePlushOverlay(
    onAdminClick: () -> Unit,
    onVictimClick: () -> Unit,
    onSignOutClick: () -> Unit,
    showDebug: Boolean = PlushScreenConfig.SHOW_DEBUG_BORDERS
) {
    PlushScreenBackground(backgroundResId = R.drawable.bg_difnet) {
        InvisibleHitBoxPercent(0.04f, 0.338f, 0.92f, 0.148f, onAdminClick, "Admin Mode", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.04f, 0.508f, 0.92f, 0.148f, onVictimClick, "Victim Mode", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.05f, 0.688f, 0.90f, 0.105f, onSignOutClick, "Sign Out", showDebugBorder = showDebug)
    }
}

@Composable
fun DeviceListPlushOverlay(
    onPairClick: () -> Unit,
    onCloseClick: () -> Unit,
    onLockClick: () -> Unit,
    onExitClick: () -> Unit,
    onRestartClick: () -> Unit,
    onStartClick: () -> Unit,
    onHideClick: () -> Unit,
    onShowClick: () -> Unit,
    showDebug: Boolean = PlushScreenConfig.SHOW_DEBUG_BORDERS
) {
    PlushScreenBackground(backgroundResId = R.drawable.bg_dn_admin_panel) {
        InvisibleHitBoxPercent(0.05f, 0.205f, 0.90f, 0.105f, onPairClick, "Pair", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.09f, 0.632f, 0.82f, 0.080f, onCloseClick, "Close", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.10f, 0.722f, 0.19f, 0.080f, onLockClick, "Lock", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.30f, 0.722f, 0.19f, 0.080f, onExitClick, "Exit", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.50f, 0.722f, 0.19f, 0.080f, onRestartClick, "Restart", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.70f, 0.722f, 0.19f, 0.080f, onStartClick, "Start", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.10f, 0.812f, 0.39f, 0.080f, onHideClick, "Hide App", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.51f, 0.812f, 0.39f, 0.080f, onShowClick, "Show App", showDebugBorder = showDebug)
    }
}

@Composable
fun DifNetVictimPlushOverlay(
    pairingCode: String = "",
    onRefreshCodeClick: () -> Unit,
    onAccessibilityClick: () -> Unit,
    onAdminClick: () -> Unit,
    onBatteryClick: () -> Unit,
    showDebug: Boolean = PlushScreenConfig.SHOW_DEBUG_BORDERS
) {
    PlushScreenBackground(backgroundResId = R.drawable.bg_dn_victim_panel) {
        if (pairingCode.isNotBlank()) {
            DynamicOverlayText(pairingCode, 0.18f, 0.43f, 0.64f, 0.065f, fontSizeSp = 24)
        }
        InvisibleHitBoxPercent(0.10f, 0.50f, 0.80f, 0.070f, onRefreshCodeClick, "Refresh QR / Code", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.10f, 0.648f, 0.80f, 0.060f, onAccessibilityClick, "Accessibility", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.10f, 0.713f, 0.80f, 0.060f, onAdminClick, "Device Admin", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.10f, 0.778f, 0.80f, 0.060f, onBatteryClick, "Battery", showDebugBorder = showDebug)
    }
}

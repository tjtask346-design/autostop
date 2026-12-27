package com.autostop.remote.ui.components

import androidx.compose.runtime.Composable
import com.autostop.remote.R

@Composable
fun MainPlushOverlay(
    onSameNetClick: () -> Unit,
    onDifNetClick: () -> Unit,
    showDebug: Boolean = PlushScreenConfig.SHOW_DEBUG_BORDERS
) {
    PlushScreenBackground(backgroundResId = R.drawable.bg_home) {
        InvisibleHitBoxPercent(0.08f, 0.50f, 0.84f, 0.14f, onSameNetClick, "SameNet", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.08f, 0.66f, 0.84f, 0.14f, onDifNetClick, "DifNet", showDebugBorder = showDebug)
    }
}

@Composable
fun LocalModePlushOverlay(
    onAuthorClick: () -> Unit,
    onClientClick: () -> Unit,
    showDebug: Boolean = PlushScreenConfig.SHOW_DEBUG_BORDERS
) {
    PlushScreenBackground(backgroundResId = R.drawable.bg_samenet) {
        InvisibleHitBoxPercent(0.08f, 0.48f, 0.84f, 0.15f, onAuthorClick, "Admin Mode", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.08f, 0.65f, 0.84f, 0.15f, onClientClick, "Victim Mode", showDebugBorder = showDebug)
    }
}

@Composable
fun AuthorPlushOverlay(
    onOffClick: () -> Unit,
    onHomeClick: () -> Unit,
    showDebug: Boolean = PlushScreenConfig.SHOW_DEBUG_BORDERS
) {
    PlushScreenBackground(backgroundResId = R.drawable.bg_sn_admin_panel) {
        InvisibleHitBoxPercent(0.09f, 0.74f, 0.82f, 0.085f, onOffClick, "OFF", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.09f, 0.84f, 0.82f, 0.085f, onHomeClick, "Back to Home", showDebugBorder = showDebug)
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
        DynamicPinField(pin, onPinChange, "Admin PIN (4 digits)", 0.09f, 0.255f, 0.82f, 0.055f)
        InvisibleHitBoxPercent(0.09f, 0.325f, 0.82f, 0.065f, onStartClick, "Start Service", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.09f, 0.398f, 0.82f, 0.065f, onStopClick, "Stop Service", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.09f, 0.562f, 0.82f, 0.062f, onAccessibilityClick, "Accessibility Service", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.09f, 0.634f, 0.82f, 0.062f, onAdminClick, "Device Admin", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.09f, 0.706f, 0.82f, 0.062f, onShizukuClick, "Shizuku Permission", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.09f, 0.778f, 0.82f, 0.062f, onBatteryClick, "Disable Battery Optimization", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.09f, 0.885f, 0.82f, 0.068f, onHomeClick, "Back", showDebugBorder = showDebug)
    }
}

@Composable
fun LoginPlushOverlay(
    onSignInClick: () -> Unit,
    showDebug: Boolean = PlushScreenConfig.SHOW_DEBUG_BORDERS
) {
    PlushScreenBackground(backgroundResId = R.drawable.bg_sign_in) {
        InvisibleHitBoxPercent(0.09f, 0.53f, 0.82f, 0.11f, onSignInClick, "Sign in with Google", showDebugBorder = showDebug)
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
        InvisibleHitBoxPercent(0.08f, 0.34f, 0.84f, 0.14f, onAdminClick, "Admin Mode", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.08f, 0.51f, 0.84f, 0.14f, onVictimClick, "Victim Mode", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.09f, 0.69f, 0.82f, 0.10f, onSignOutClick, "Sign Out", showDebugBorder = showDebug)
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
        InvisibleHitBoxPercent(0.09f, 0.21f, 0.82f, 0.10f, onPairClick, "Pair", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.13f, 0.635f, 0.74f, 0.075f, onCloseClick, "Close", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.14f, 0.725f, 0.17f, 0.075f, onLockClick, "Lock", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.32f, 0.725f, 0.17f, 0.075f, onExitClick, "Exit", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.50f, 0.725f, 0.17f, 0.075f, onRestartClick, "Restart", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.68f, 0.725f, 0.17f, 0.075f, onStartClick, "Start", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.14f, 0.815f, 0.35f, 0.075f, onHideClick, "Hide App", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.51f, 0.815f, 0.35f, 0.075f, onShowClick, "Show App", showDebugBorder = showDebug)
    }
}

@Composable
fun DifNetVictimPlushOverlay(
    onRefreshCodeClick: () -> Unit,
    onAccessibilityClick: () -> Unit,
    onAdminClick: () -> Unit,
    onBatteryClick: () -> Unit,
    showDebug: Boolean = PlushScreenConfig.SHOW_DEBUG_BORDERS
) {
    PlushScreenBackground(backgroundResId = R.drawable.bg_dn_victim_panel) {
        InvisibleHitBoxPercent(0.15f, 0.50f, 0.70f, 0.065f, onRefreshCodeClick, "QR / Code", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.15f, 0.65f, 0.70f, 0.055f, onAccessibilityClick, "Accessibility", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.15f, 0.715f, 0.70f, 0.055f, onAdminClick, "Device Admin", showDebugBorder = showDebug)
        InvisibleHitBoxPercent(0.15f, 0.78f, 0.70f, 0.055f, onBatteryClick, "Battery", showDebugBorder = showDebug)
    }
}

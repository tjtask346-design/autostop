package com.autostop.remote.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.autostop.remote.ui.theme.AutoStopLogoWithGlow
import com.autostop.remote.ui.theme.AutoStopWordmark
import com.autostop.remote.ui.theme.GlassTerminalPanel
import com.autostop.remote.ui.theme.MatrixTerminalBackground
import com.autostop.remote.ui.theme.TerminalColors
import com.autostop.remote.ui.theme.TerminalIconKind
import com.autostop.remote.ui.theme.TerminalTopBar
import com.autostop.remote.ui.theme.rememberCursorBlinkAlpha
import com.autostop.remote.ui.theme.rememberMatrixClockMs

@Composable
fun MainPlushOverlay(
    onSameNetClick: () -> Unit,
    onDifNetClick: () -> Unit,
    showDebug: Boolean = false
) {
    val _unused = showDebug
    val timeMs = rememberMatrixClockMs()
    val cursorAlpha = rememberCursorBlinkAlpha()
    var rootSize by remember { mutableLongStateOf(0L) }
    val rootW = (rootSize shr 32).toInt()
    val rootH = (rootSize and 0xFFFFFFFFL).toInt()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TerminalColors.Background)
            .onSizeChanged { sz ->
                rootSize = (sz.width.toLong() shl 32) or (sz.height.toLong() and 0xFFFFFFFFL)
            }
    ) {
        MatrixTerminalBackground(timeMs = timeMs, modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TerminalTopBar(command = "./start")
            Spacer(modifier = Modifier.height(28.dp))
            AutoStopLogoWithGlow()
            Spacer(modifier = Modifier.height(18.dp))
            AutoStopWordmark(cursorAlpha = cursorAlpha)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "SELECT_CONNECTION_MODE",
                color = TerminalColors.DimGreenGray,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                letterSpacing = 3.sp
            )
            Spacer(modifier = Modifier.height(32.dp))

            GlassTerminalPanel(
                pathLabel = "~/samenet",
                title = "SameNet",
                subtitle = "SAME_WIFI  //  NO_ACCOUNT",
                badgeText = "[OK]",
                iconKind = TerminalIconKind.WIFI,
                onClick = onSameNetClick,
                timeMs = timeMs,
                rootWidthPx = rootW,
                rootHeightPx = rootH,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            GlassTerminalPanel(
                pathLabel = "~/difnet",
                title = "DifNet",
                subtitle = "CROSS_NETWORK  //  INTERNET",
                badgeText = "[OK]",
                iconKind = TerminalIconKind.GLOBE,
                onClick = onDifNetClick,
                timeMs = timeMs,
                rootWidthPx = rootW,
                rootHeightPx = rootH,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
            )
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun AuthorPlushOverlay(
    pinText: String = "",
    statusText: String = "",
    onOffClick: () -> Unit,
    onHomeClick: () -> Unit,
    showDebug: Boolean = false
) {
    val _unused = showDebug
    val timeMs = rememberMatrixClockMs()
    val cursorAlpha = rememberCursorBlinkAlpha()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TerminalColors.Background)
    ) {
        MatrixTerminalBackground(timeMs = timeMs, modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TerminalTopBar(command = "./session --control")
            Spacer(modifier = Modifier.height(24.dp))
            AutoStopWordmark(cursorAlpha = cursorAlpha)
            Spacer(modifier = Modifier.height(18.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .background(TerminalColors.PanelTint, RoundedCornerShape(8.dp))
                    .border(1.dp, TerminalColors.BorderGreen, RoundedCornerShape(8.dp))
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (statusText.isNotBlank()) statusText else "SESSION_ACTIVE",
                    color = TerminalColors.DimGreenGray,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp
                )
                if (pinText.isNotBlank()) {
                    Text(
                        text = "PIN: $pinText",
                        color = TerminalColors.TerminalGreen,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            GlassTerminalPanel(
                pathLabel = "~/session/kill",
                title = "OFF",
                subtitle = "TERMINATE_CONNECTION",
                badgeText = "[STOP]",
                iconKind = TerminalIconKind.POWER,
                isDanger = true,
                onClick = onOffClick,
                timeMs = timeMs,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            GlassTerminalPanel(
                pathLabel = "~/home",
                title = "Home",
                subtitle = "RETURN_TO_ROOT_MENU",
                badgeText = "[BACK]",
                iconKind = TerminalIconKind.BACK,
                onClick = onHomeClick,
                timeMs = timeMs,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
            )
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun ClientPlushOverlay(
    statusText: String = "",
    detailText: String = "",
    onDisconnectClick: () -> Unit = {},
    onBackClick: () -> Unit = {},
    showDebug: Boolean = false,
    pin: String = "",
    onPinChange: (String) -> Unit = {},
    onStartClick: () -> Unit = {},
    onStopClick: () -> Unit = {},
    onAccessibilityClick: () -> Unit = {},
    onAdminClick: () -> Unit = {},
    onShizukuClick: () -> Unit = {},
    onBatteryClick: () -> Unit = {},
    onHomeClick: () -> Unit = {}
) {
    val _unused = showDebug
    TerminalSubScreenShell(
        command = "./client --connect",
        title = "Client Mode",
        subtitle = if (statusText.isNotBlank()) statusText else "CONNECTED_PEER",
        detailText = detailText,
        primaryLabel = "Disconnect",
        primarySub = "CLOSE_ACTIVE_LINK",
        primaryBadge = "[STOP]",
        primaryDanger = true,
        primaryIcon = TerminalIconKind.POWER,
        onPrimaryClick = onDisconnectClick,
        secondaryLabel = "Back",
        secondarySub = "RETURN_PREVIOUS",
        secondaryBadge = "[BACK]",
        secondaryIcon = TerminalIconKind.BACK,
        onSecondaryClick = onBackClick
    )
}

@Composable
fun LocalModePlushOverlay(
    statusText: String = "",
    onHostClick: () -> Unit = {},
    onClientClick: () -> Unit = {},
    onBackClick: () -> Unit = {},
    showDebug: Boolean = false,
    onAuthorClick: () -> Unit = {}
) {
    val _unused = showDebug
    TerminalSubScreenShell(
        command = "./samenet --mode",
        title = "SameNet",
        subtitle = if (statusText.isNotBlank()) statusText else "LOCAL_WIFI_MODE",
        detailText = "HOST_OR_JOIN_ON_SAME_SUBNET",
        primaryLabel = "Host Session",
        primarySub = "START_LOCAL_SERVER",
        primaryBadge = "[OK]",
        primaryDanger = false,
        primaryIcon = TerminalIconKind.WIFI,
        onPrimaryClick = onHostClick,
        secondaryLabel = "Join Client",
        secondarySub = "CONNECT_TO_HOST",
        secondaryBadge = "[OK]",
        secondaryIcon = TerminalIconKind.GLOBE,
        onSecondaryClick = onClientClick,
        tertiaryLabel = "Back",
        tertiarySub = "RETURN_TO_HOME",
        onTertiaryClick = onBackClick
    )
}

@Composable
fun DeviceListPlushOverlay(
    statusText: String = "",
    onRefreshClick: () -> Unit = {},
    onBackClick: () -> Unit = {},
    showDebug: Boolean = false,
    onPairClick: () -> Unit = {},
    onCloseClick: () -> Unit = {},
    onLockClick: () -> Unit = {},
    onExitClick: () -> Unit = {},
    onRestartClick: () -> Unit = {},
    onStartClick: () -> Unit = {},
    onHideClick: () -> Unit = {},
    onShowClick: () -> Unit = {}
) {
    val _unused = showDebug
    TerminalSubScreenShell(
        command = "./scan --devices",
        title = "Devices",
        subtitle = if (statusText.isNotBlank()) statusText else "SCANNING_NETWORK",
        detailText = "SELECT_TARGET_FROM_ACTIVITY_LIST",
        primaryLabel = "Rescan",
        primarySub = "REFRESH_PEER_LIST",
        primaryBadge = "[RUN]",
        primaryDanger = false,
        primaryIcon = TerminalIconKind.WIFI,
        onPrimaryClick = onRefreshClick,
        secondaryLabel = "Back",
        secondarySub = "RETURN_PREVIOUS",
        secondaryBadge = "[BACK]",
        secondaryIcon = TerminalIconKind.BACK,
        onSecondaryClick = onBackClick
    )
}

@Composable
fun DifNetModePlushOverlay(
    statusText: String = "",
    onControllerClick: () -> Unit = {},
    onTargetClick: () -> Unit = {},
    onBackClick: () -> Unit = {},
    showDebug: Boolean = false,
    onAdminClick: () -> Unit = {},
    onVictimClick: () -> Unit = {},
    onSignOutClick: () -> Unit = {}
) {
    val _unused = showDebug
    TerminalSubScreenShell(
        command = "./difnet --role",
        title = "DifNet",
        subtitle = if (statusText.isNotBlank()) statusText else "CROSS_NETWORK_MODE",
        detailText = "RELAY_OVER_INTERNET",
        primaryLabel = "Controller",
        primarySub = "REMOTE_COMMAND_CONSOLE",
        primaryBadge = "[OK]",
        primaryDanger = false,
        primaryIcon = TerminalIconKind.GLOBE,
        onPrimaryClick = onControllerClick,
        secondaryLabel = "Target Device",
        secondarySub = "REGISTER_ENDPOINT",
        secondaryBadge = "[OK]",
        secondaryIcon = TerminalIconKind.POWER,
        onSecondaryClick = onTargetClick,
        tertiaryLabel = "Back",
        tertiarySub = "RETURN_TO_HOME",
        onTertiaryClick = onBackClick
    )
}

@Composable
fun DifNetVictimPlushOverlay(
    pinText: String = "",
    statusText: String = "",
    onStopClick: () -> Unit = {},
    onBackClick: () -> Unit = {},
    showDebug: Boolean = false,
    onRefreshCodeClick: (String) -> Unit = {},
    onAccessibilityClick: () -> Unit = {},
    onAdminClick: () -> Unit = {},
    onBatteryClick: () -> Unit = {}
) {
    val _unused = showDebug
    val detail = if (pinText.isNotBlank()) "PAIR_CODE: $pinText" else ""
    TerminalSubScreenShell(
        command = "./difnet --target",
        title = "Target Active",
        subtitle = if (statusText.isNotBlank()) statusText else "WAITING_FOR_CONTROLLER",
        detailText = detail,
        primaryLabel = "Stop",
        primarySub = "TERMINATE_TARGET_SESSION",
        primaryBadge = "[STOP]",
        primaryDanger = true,
        primaryIcon = TerminalIconKind.POWER,
        onPrimaryClick = onStopClick,
        secondaryLabel = "Back",
        secondarySub = "RETURN_PREVIOUS",
        secondaryBadge = "[BACK]",
        secondaryIcon = TerminalIconKind.BACK,
        onSecondaryClick = onBackClick
    )
}

@Composable
fun LoginPlushOverlay(
    statusText: String = "",
    onContinueClick: () -> Unit = {},
    onBackClick: () -> Unit = {},
    showDebug: Boolean = false,
    onSignInClick: () -> Unit = {}
) {
    val _unused = showDebug
    TerminalSubScreenShell(
        command = "./auth --session",
        title = "Session Auth",
        subtitle = if (statusText.isNotBlank()) statusText else "VERIFY_CREDENTIALS",
        detailText = "SECURE_HANDSHAKE_READY",
        primaryLabel = "Continue",
        primarySub = "AUTHENTICATE_NOW",
        primaryBadge = "[OK]",
        primaryDanger = false,
        primaryIcon = TerminalIconKind.GLOBE,
        onPrimaryClick = onContinueClick,
        secondaryLabel = "Back",
        secondarySub = "RETURN_TO_HOME",
        secondaryBadge = "[BACK]",
        secondaryIcon = TerminalIconKind.BACK,
        onSecondaryClick = onBackClick
    )
}

@Composable
private fun TerminalSubScreenShell(
    command: String,
    title: String,
    subtitle: String,
    detailText: String = "",
    primaryLabel: String,
    primarySub: String,
    primaryBadge: String,
    primaryDanger: Boolean,
    primaryIcon: TerminalIconKind,
    onPrimaryClick: () -> Unit,
    secondaryLabel: String,
    secondarySub: String,
    secondaryBadge: String,
    secondaryIcon: TerminalIconKind,
    onSecondaryClick: () -> Unit,
    tertiaryLabel: String? = null,
    tertiarySub: String = "",
    onTertiaryClick: () -> Unit = {}
) {
    val timeMs = rememberMatrixClockMs()
    val cursorAlpha = rememberCursorBlinkAlpha()
    var rootSize by remember { mutableLongStateOf(0L) }
    val rootW = (rootSize shr 32).toInt()
    val rootH = (rootSize and 0xFFFFFFFFL).toInt()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TerminalColors.Background)
            .onSizeChanged { sz ->
                rootSize = (sz.width.toLong() shl 32) or (sz.height.toLong() and 0xFFFFFFFFL)
            }
    ) {
        MatrixTerminalBackground(timeMs = timeMs, modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TerminalTopBar(command = command)
            Spacer(modifier = Modifier.height(24.dp))
            AutoStopWordmark(cursorAlpha = cursorAlpha)
            Spacer(modifier = Modifier.height(18.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .background(TerminalColors.PanelTint, RoundedCornerShape(8.dp))
                    .border(1.dp, TerminalColors.BorderGreen, RoundedCornerShape(8.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = title,
                    color = TerminalColors.TerminalGreen,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    color = TerminalColors.DimGreenGray,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp
                )
                if (detailText.isNotBlank()) {
                    Text(
                        text = detailText,
                        color = TerminalColors.CrispWhite,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            GlassTerminalPanel(
                pathLabel = "~/action/primary",
                title = primaryLabel,
                subtitle = primarySub,
                badgeText = primaryBadge,
                iconKind = primaryIcon,
                isDanger = primaryDanger,
                onClick = onPrimaryClick,
                timeMs = timeMs,
                rootWidthPx = rootW,
                rootHeightPx = rootH,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            GlassTerminalPanel(
                pathLabel = "~/action/secondary",
                title = secondaryLabel,
                subtitle = secondarySub,
                badgeText = secondaryBadge,
                iconKind = secondaryIcon,
                onClick = onSecondaryClick,
                timeMs = timeMs,
                rootWidthPx = rootW,
                rootHeightPx = rootH,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
            )

            if (tertiaryLabel != null) {
                Spacer(modifier = Modifier.height(14.dp))
                GlassTerminalPanel(
                    pathLabel = "~/home",
                    title = tertiaryLabel,
                    subtitle = tertiarySub,
                    badgeText = "[BACK]",
                    iconKind = TerminalIconKind.BACK,
                    onClick = onTertiaryClick,
                    timeMs = timeMs,
                    rootWidthPx = rootW,
                    rootHeightPx = rootH,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

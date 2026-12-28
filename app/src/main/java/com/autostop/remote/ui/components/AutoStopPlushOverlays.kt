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

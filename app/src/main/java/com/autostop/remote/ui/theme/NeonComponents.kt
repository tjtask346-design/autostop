package com.autostop.remote.ui.theme

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

@Composable
fun NeonTopPromptBar(
    command: String = "./start",
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = AutoStopColors.PrimaryGreen, fontWeight = FontWeight.Bold)) {
                    append("root@autostop:~$ ")
                }
                withStyle(SpanStyle(color = AutoStopColors.WhiteText, fontWeight = FontWeight.Medium)) {
                    append(command)
                }
            },
            fontFamily = FontFamily.Monospace,
            fontSize = 15.sp,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(AutoStopColors.PrimaryGreen)
        )
    }
}

@Composable
fun NeonCard(
    pathLabel: String? = null,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val yOffset by animateDpAsState(if (pressed && onClick != null) 2.dp else 0.dp, tween(100), label = "card_sink")
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .offset(y = yOffset)
            .shadow(
                elevation = if (pressed) 2.dp else 8.dp,
                shape = shape,
                ambientColor = AutoStopColors.PrimaryGreen.copy(alpha = 0.45f),
                spotColor = AutoStopColors.PrimaryGreen.copy(alpha = 0.45f)
            )
            .clip(shape)
            .background(AutoStopColors.CardBackground)
            .border(1.5.dp, AutoStopColors.BorderGreen, shape)
            .then(
                if (onClick != null) Modifier.clickable(interactionSource = interaction, indication = null, onClick = onClick)
                else Modifier
            )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (pathLabel != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(Modifier.size(10.dp).clip(CircleShape).background(AutoStopColors.RedIndicator))
                        Box(Modifier.size(10.dp).clip(CircleShape).background(AutoStopColors.YellowIndicator))
                        Box(Modifier.size(10.dp).clip(CircleShape).background(AutoStopColors.PrimaryGreen))
                    }
                    Text(
                        text = pathLabel,
                        color = AutoStopColors.SecondaryText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(AutoStopColors.BorderGreen.copy(alpha = 0.45f))
                )
            }
            Box(modifier = Modifier.padding(14.dp)) {
                content()
            }
        }
    }
}

@Composable
fun NeonButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = AutoStopColors.PrimaryGreen
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val yOffset by animateDpAsState(if (pressed) 2.dp else 0.dp, tween(100), label = "btn_sink")
    val shape = RoundedCornerShape(10.dp)

    Box(
        modifier = modifier
            .offset(y = yOffset)
            .clip(shape)
            .background(if (pressed) AutoStopColors.DarkGreenSurface else AutoStopColors.Background)
            .border(1.5.dp, accentColor, shape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = accentColor,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            letterSpacing = 0.8.sp
        )
    }
}

@Composable
fun NeonTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(AutoStopColors.CardBackground)
            .border(1.2.dp, AutoStopColors.BorderGreen, shape)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                color = AutoStopColors.SecondaryText.copy(alpha = 0.6f),
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = TextStyle(
                color = AutoStopColors.WhiteText,
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp
            ),
            cursorBrush = SolidColor(AutoStopColors.PrimaryGreen),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun NeonStatusIndicator(
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier
) {
    val color = if (active) AutoStopColors.PrimaryGreen else AutoStopColors.RedIndicator
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = "[$label]",
            color = color,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
        )
    }
}

@Composable
fun NeonDialog(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        NeonCard(pathLabel = "~/dialog/$title") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = title,
                    color = AutoStopColors.PrimaryGreen,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                content()
            }
        }
    }
}

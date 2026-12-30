package com.autostop.remote.ui.theme

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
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
                .background(
                    Brush.horizontalGradient(
                        listOf(AutoStopColors.PrimaryGreen, Color.Transparent)
                    )
                )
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
    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .shadow(
                elevation = if (pressed) 6.dp else 14.dp,
                shape = shape,
                ambientColor = AutoStopColors.PrimaryGreen.copy(alpha = 0.35f),
                spotColor = AutoStopColors.PrimaryGreen.copy(alpha = 0.45f)
            )
            .clip(shape)
            .then(
                if (onClick != null) Modifier.clickable(interactionSource = interaction, indication = null, onClick = onClick)
                else Modifier
            )
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val r = 18.dp.toPx()
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF10341F), Color(0xFF04160C), Color(0xFF0C2A19))
                ),
                cornerRadius = CornerRadius(r)
            )
            val sheen = Path().apply {
                moveTo(w * 0.05f, 0f)
                lineTo(w * 0.45f, 0f)
                lineTo(w * 0.18f, h)
                lineTo(0f, h)
                close()
            }
            drawPath(sheen, Color.White.copy(alpha = 0.14f))
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(Color.White.copy(alpha = 0.55f), Color.Transparent)
                ),
                start = Offset(18.dp.toPx(), 1.5.dp.toPx()),
                end = Offset(w - 18.dp.toPx(), 1.5.dp.toPx()),
                strokeWidth = 2f
            )
            drawRoundRect(
                color = AutoStopColors.BorderGreen.copy(alpha = 0.78f),
                cornerRadius = CornerRadius(r),
                style = Stroke(width = 1.5f)
            )
        }
        Column(modifier = Modifier.fillMaxWidth()) {
            if (pathLabel != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(Modifier.size(9.dp).clip(CircleShape).background(AutoStopColors.RedIndicator))
                        Box(Modifier.size(9.dp).clip(CircleShape).background(AutoStopColors.YellowIndicator))
                        Box(Modifier.size(9.dp).clip(CircleShape).background(AutoStopColors.PrimaryGreen))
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
                        .background(AutoStopColors.BorderGreen.copy(alpha = 0.4f))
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
    val shape = RoundedCornerShape(12.dp)

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    if (pressed) listOf(Color(0xFF1A4B2E), Color(0xFF072112))
                    else listOf(Color(0xFF123822), Color(0xFF04140B))
                )
            )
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
            letterSpacing = 0.8.sp,
            style = TextStyle(
                shadow = Shadow(color = accentColor.copy(alpha = 0.55f), blurRadius = 12f)
            )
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
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(AutoStopColors.CardBackground)
            .border(1.3.dp, AutoStopColors.BorderGreen.copy(alpha = 0.8f), shape)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                color = AutoStopColors.SecondaryText.copy(alpha = 0.65f),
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
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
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
                    color = AutoStopColors.PrimaryText,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                content()
            }
        }
    }
}

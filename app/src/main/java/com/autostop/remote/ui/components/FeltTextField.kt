package com.autostop.remote.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.autostop.remote.ui.theme.FeltColors
import com.autostop.remote.ui.theme.FeltShapes

@Composable
fun FeltTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    maxLength: Int = Int.MAX_VALUE,
    monospace: Boolean = false,
    centered: Boolean = false,
) {
    var isFocused by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(FeltColors.IceWhite, FeltShapes.InputField)
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) FeltColors.AccentSky
                        else FeltColors.Thread.copy(alpha = 0.4f),
                shape = FeltShapes.InputField,
            )
            .padding(horizontal = 20.dp, vertical = 16.dp),
        contentAlignment = if (centered) Alignment.Center else Alignment.CenterStart,
    ) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                color = FeltColors.MutedSlate.copy(alpha = 0.65f),
                fontSize = 15.sp,
                textAlign = if (centered) TextAlign.Center else TextAlign.Start,
            )
        }
        BasicTextField(
            value = value,
            onValueChange = { new ->
                if (new.length <= maxLength) onValueChange(new)
            },
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { isFocused = it.isFocused },
            textStyle = TextStyle(
                color = FeltColors.DeepNavy,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = if (monospace) FontFamily.Monospace else FontFamily.Default,
                textAlign = if (centered) TextAlign.Center else TextAlign.Start,
            ),
            cursorBrush = SolidColor(FeltColors.AccentSky),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = true,
        )
    }
}

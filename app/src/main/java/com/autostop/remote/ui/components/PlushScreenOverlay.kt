package com.autostop.remote.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PlushScreenBackground(
    @DrawableRes backgroundResId: Int,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = backgroundResId),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        content()
    }
}

/**
 * স্ক্রিনের শতাংশ (0.0f..1.0f) অনুযায়ী অদৃশ্য ক্লিকেবল বাটন।
 * কোনো অ্যানিমেশন বা রিপল নেই।
 */
@Composable
fun BoxScope.InvisibleHitBoxPercent(
    leftFraction: Float,
    topFraction: Float,
    widthFraction: Float,
    heightFraction: Float,
    onClick: () -> Unit,
    contentDescription: String,
    cornerRadius: Dp = 28.dp,
    showDebugBorder: Boolean = false
) {
    val parentWidth = constraints.maxWidth
    val parentHeight = constraints.maxHeight

    // BoxWithConstraints constraints are in px; convert safely via density-free ratio using LocalDensity
    val density = androidx.compose.ui.platform.LocalDensity.current
    val w = with(density) { (parentWidth * widthFraction).toDp() }
    val h = with(density) { (parentHeight * heightFraction).toDp() }
    val x = with(density) { (parentWidth * leftFraction).toDp() }
    val y = with(density) { (parentHeight * topFraction).toDp() }

    val debugModifier = if (showDebugBorder) {
        Modifier
            .border(2.dp, Color.Red.copy(alpha = 0.85f), RoundedCornerShape(cornerRadius))
            .background(Color.Red.copy(alpha = 0.14f), RoundedCornerShape(cornerRadius))
    } else {
        Modifier
    }

    Box(
        modifier = Modifier
            .align(Alignment.TopStart)
            .offset(x = x, y = y)
            .size(width = w, height = h)
            .clip(RoundedCornerShape(cornerRadius))
            .then(debugModifier)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClickLabel = contentDescription,
                onClick = onClick
            )
    )
}

@Composable
fun BoxScope.DynamicOverlayText(
    text: String,
    leftFraction: Float,
    topFraction: Float,
    widthFraction: Float,
    heightFraction: Float,
    color: Color = Color(0xFF2B2623),
    fontSizeSp: Int = 15,
    fontWeight: FontWeight = FontWeight.SemiBold,
    textAlign: TextAlign = TextAlign.Center,
    backgroundColor: Color = Color.Transparent
) {
    val density = androidx.compose.ui.platform.LocalDensity.current
    val w = with(density) { (constraints.maxWidth * widthFraction).toDp() }
    val h = with(density) { (constraints.maxHeight * heightFraction).toDp() }
    val x = with(density) { (constraints.maxWidth * leftFraction).toDp() }
    val y = with(density) { (constraints.maxHeight * topFraction).toDp() }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .align(Alignment.TopStart)
            .offset(x = x, y = y)
            .size(width = w, height = h)
            .background(backgroundColor, RoundedCornerShape(16.dp))
    ) {
        Text(
            text = text,
            color = color,
            fontSize = fontSizeSp.sp,
            fontWeight = fontWeight,
            textAlign = textAlign,
            maxLines = 2
        )
    }
}

@Composable
fun BoxScope.DynamicPinField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leftFraction: Float,
    topFraction: Float,
    widthFraction: Float,
    heightFraction: Float
) {
    val density = androidx.compose.ui.platform.LocalDensity.current
    val w = with(density) { (constraints.maxWidth * widthFraction).toDp() }
    val h = with(density) { (constraints.maxHeight * heightFraction).toDp() }
    val x = with(density) { (constraints.maxWidth * leftFraction).toDp() }
    val y = with(density) { (constraints.maxHeight * topFraction).toDp() }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .align(Alignment.TopStart)
            .offset(x = x, y = y)
            .size(width = w, height = h)
            .background(Color(0xFFF7F2E7).copy(alpha = 0.92f), RoundedCornerShape(24.dp))
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            cursorBrush = SolidColor(Color(0xFF4A3F35)),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = TextStyle(
                color = Color(0xFF2B2623),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            ),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.Center) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = Color(0xFF7A726B),
                            fontSize = 16.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                    inner()
                }
            }
        )
    }
}

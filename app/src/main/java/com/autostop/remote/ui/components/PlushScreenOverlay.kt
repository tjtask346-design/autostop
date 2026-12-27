package com.autostop.remote.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * ফুল-স্ক্রিন স্ট্যাটিক ফ্লাফি UI ব্যাকগ্রাউন্ড র‍্যাপার।
 * এর ভেতরে যেকোনো জায়গায় InvisibleHitBox বসিয়ে ক্লিক ইভেন্ট দেওয়া যাবে।
 */
@Composable
fun PlushScreenBackground(
    @DrawableRes backgroundResId: Int,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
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
 * অদৃশ্য ক্লিকেবল বাটন (কোনো অ্যানিমেশন বা রিপল ছাড়া)।
 * showDebugBorder = true করলে বাটনের জায়গা লাল বর্ডার দিয়ে দেখা যাবে।
 */
@Composable
fun BoxScope.InvisibleHitBox(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    alignment: Alignment = Alignment.TopCenter,
    topPadding: Dp = 0.dp,
    bottomPadding: Dp = 0.dp,
    horizontalPadding: Dp = 24.dp,
    height: Dp = 64.dp,
    cornerRadius: Dp = 28.dp,
    showDebugBorder: Boolean = false
) {
    val borderMod = if (showDebugBorder) {
        Modifier
            .border(2.dp, Color.Red.copy(alpha = 0.8f), RoundedCornerShape(cornerRadius))
            .background(Color.Red.copy(alpha = 0.12f), RoundedCornerShape(cornerRadius))
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .align(alignment)
            .padding(
                top = topPadding,
                bottom = bottomPadding,
                start = horizontalPadding,
                end = horizontalPadding
            )
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(cornerRadius))
            .then(borderMod)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onClick
            )
    )
}

package com.example.piggybank.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.piggybank.R

/**
 * Пинки: 3D-поросёнок с прозрачным фоном (вырезан из исходного фото).
 * Лёгкое «дыхание» делает его живым, но не отвлекает.
 */
@Composable
internal fun PiggyCharacter(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "pinky-breath")
    val breath by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breath"
    )
    Image(
        painter = painterResource(id = R.drawable.pinky_reference),
        contentDescription = "Пинки — розовый 3D-поросёнок",
        modifier = modifier.graphicsLayer {
            transformOrigin = TransformOrigin(0.5f, 1f)
            scaleX = 1f + 0.012f * breath
            scaleY = 1f + 0.03f * breath
        },
        contentScale = ContentScale.Fit
    )
}

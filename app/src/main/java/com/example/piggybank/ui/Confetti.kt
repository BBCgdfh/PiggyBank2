package com.example.piggybank.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import kotlin.math.sin
import kotlin.random.Random

private class Particle(
    val x: Float = Random.nextFloat(),
    val speed: Float = 0.7f + Random.nextFloat() * 0.6f,
    val sway: Float = 2f + Random.nextFloat() * 6f,
    val size: Float = 10f + Random.nextFloat() * 14f,
    val color: Color = listOf(
        Color(0xFFFF5252), Color(0xFFFFC107), Color(0xFF4CAF50),
        Color(0xFF2196F3), Color(0xFFE040FB)
    ).random()
)

/** Конфетти: при каждом увеличении [trigger] запускается новый «салют». */
@Composable
fun ConfettiOverlay(trigger: Int, modifier: Modifier = Modifier) {
    val progress = remember { Animatable(1f) }
    val particles = remember(trigger) { List(90) { Particle() } }

    LaunchedEffect(trigger) {
        if (trigger > 0) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(2800, easing = LinearEasing))
        }
    }

    if (progress.value < 1f) {
        Canvas(modifier.fillMaxSize()) {
            val t = progress.value
            particles.forEach { p ->
                val x = p.x * size.width + sin(t * p.sway * 6f) * 40f
                val y = -30f + t * (size.height + 60f) * p.speed
                drawRect(
                    color = p.color.copy(alpha = 1f - t * 0.6f),
                    topLeft = Offset(x, y),
                    size = Size(p.size, p.size * 0.6f)
                )
            }
        }
    }
}

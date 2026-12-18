package com.example.piggybank.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.piggybank.data.Goal

class Cover(val emoji: String, val name: String, val c1: Color, val c2: Color)

/** Готовые «фото мечты»: градиент + большая иконка. Индекс сохраняется в цели. */
val Covers = listOf(
    Cover("🏖️", "Море", Color(0xFF00B4DB), Color(0xFF0083B0)),
    Cover("✈️", "Путешествие", Color(0xFF396AFC), Color(0xFF2948FF)),
    Cover("🚗", "Авто", Color(0xFF434343), Color(0xFF000000)),
    Cover("🏍️", "Мото", Color(0xFFF7971E), Color(0xFFFF512F)),
    Cover("📱", "Телефон", Color(0xFF7F00FF), Color(0xFFE100FF)),
    Cover("💻", "Ноутбук", Color(0xFF283E51), Color(0xFF4B79A1)),
    Cover("🏠", "Дом", Color(0xFF11998E), Color(0xFF38EF7D)),
    Cover("💍", "Свадьба", Color(0xFFFF758C), Color(0xFFFF7EB3)),
    Cover("🎁", "Подарок", Color(0xFFEB3349), Color(0xFFF45C43)),
    Cover("🎓", "Учёба", Color(0xFF1D976C), Color(0xFF93F9B9)),
    Cover("🐶", "Питомец", Color(0xFFFDC830), Color(0xFFF37335)),
    Cover("💰", "Сбережения", Color(0xFF5B86E5), Color(0xFF36D1DC)),
    Cover("🏔️", "Горы", Color(0xFF304352), Color(0xFF6A85B6)),
    Cover("🎮", "Игры", Color(0xFF8E2DE2), Color(0xFF4A00E0))
)

@Composable
fun CoverArt(index: Int, modifier: Modifier = Modifier, emojiSize: TextUnit = 72.sp) {
    val c = Covers[index.coerceIn(0, Covers.lastIndex)]
    Box(
        modifier.background(Brush.linearGradient(listOf(c.c1, c.c2))),
        contentAlignment = Alignment.Center
    ) { Text(c.emoji, fontSize = emojiSize) }
}

/** Картинка цели: своё фото или готовая обложка. Если reveal включён, она «проявляется» с прогрессом. */
@Composable
fun GoalImage(
    goal: Goal,
    progress: Float,
    reveal: Boolean,
    modifier: Modifier = Modifier,
    emojiSize: TextUnit = 72.sp
) {
    val bitmap = remember(goal.imagePath) { goal.imagePath?.let { decodeSampled(it) } }
    val p = if (reveal) progress.coerceIn(0f, 1f) else 1f
    Box(modifier.clip(RoundedCornerShape(20.dp))) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                modifier = Modifier.fillMaxSize().alpha(0.45f + 0.55f * p),
                contentScale = ContentScale.Crop,
                colorFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.2f + 0.8f * p) })
            )
        } else {
            CoverArt(goal.coverIndex, Modifier.fillMaxSize().alpha(0.55f + 0.45f * p), emojiSize)
        }
    }
}

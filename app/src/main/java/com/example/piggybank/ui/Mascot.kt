package com.example.piggybank.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

enum class Mood { IDLE, HAPPY, SLEEP, EAT, PLAY }

class Answer(val label: String, val reaction: String?, val mood: Mood?, val openDeposit: Boolean = false)

class Bubble(val text: String, val answers: List<Answer> = emptyList())

class MascotState {
    var mood by mutableStateOf(Mood.IDLE)
    var bubble by mutableStateOf<Bubble?>(null)
    var lastActive by mutableLongStateOf(System.currentTimeMillis())

    /** Пользователь что-то делает: персонаж просыпается и не засыпает ближайшее время. */
    fun touch() {
        lastActive = System.currentTimeMillis()
        if (mood == Mood.SLEEP) mood = Mood.IDLE
    }

    fun say(text: String, newMood: Mood? = null) {
        bubble = Bubble(text)
        if (newMood != null) mood = newMood
    }

    fun cheer(text: String) = say(text, Mood.HAPPY)
}

private fun randomQuestion(hasGoals: Boolean): Bubble {
    val all = listOf(
        Bubble(
            "Хочешь отложить немного прямо сейчас? 💰",
            listOf(
                Answer("Давай!", "Умница! Открываю копилку…", Mood.HAPPY, true),
                Answer("Позже", "Хорошо, я подожду 😌", null)
            )
        ),
        Bubble(
            "Сегодня обошлось без лишних трат?",
            listOf(
                Answer("Да 🙂", "Горжусь тобой! 🐷", Mood.HAPPY),
                Answer("Почти 😅", "Бывает! Завтра получится.", null)
            )
        ),
        Bubble(
            "Мечта или импульсивная покупка?",
            listOf(
                Answer("Мечта ✨", "Вот это настрой!", Mood.HAPPY),
                Answer("Покупка 🛍️", "Эх… ну ладно. Но помни про цель!", null)
            )
        ),
        Bubble(
            "Я проголодался… покормишь? 🍎",
            listOf(
                Answer("Держи!", "Ням-ням! Спасибо!", Mood.EAT),
                Answer("Потом", "Животик урчит…", null)
            )
        ),
        Bubble(
            "Поиграем в мячик? ⚽",
            listOf(
                Answer("Давай!", "Ура, играем!", Mood.PLAY),
                Answer("Занят", "Ладно, я сам.", Mood.PLAY)
            )
        ),
        Bubble(
            "Один кофе в день за месяц это целый подарок себе ☕",
            listOf(
                Answer("Ого", "Мелочи складываются!", null),
                Answer("Знаю", "Тогда ты молодец!", null)
            )
        )
    )
    val pool = if (hasGoals) all else all.filter { b -> b.answers.none { it.openDeposit } }
    return pool.random()
}

/** Ненавязчивый персонаж внизу экрана: дышит, ест, играет, засыпает, радуется пополнениям и задаёт вопросы. */
@Composable
fun MascotBar(
    state: MascotState,
    hasGoals: Boolean,
    onOpenDeposit: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) {
        while (true) {
            delay(Random.nextLong(7_000, 13_000))
            val idle = System.currentTimeMillis() - state.lastActive
            if (state.mood == Mood.HAPPY || state.mood == Mood.EAT || state.mood == Mood.PLAY) continue
            if (idle > 45_000) {
                if (state.mood != Mood.SLEEP) {
                    state.mood = Mood.SLEEP
                    state.bubble = null
                }
                continue
            }
            if (state.mood == Mood.SLEEP || state.bubble != null) continue
            when (Random.nextInt(100)) {
                in 0..29 -> state.mood = Mood.EAT
                in 30..54 -> state.mood = Mood.PLAY
                else -> state.bubble = randomQuestion(hasGoals)
            }
        }
    }
    // временные настроения (радость, еда, игра) сами возвращаются в обычное состояние
    LaunchedEffect(state.mood) {
        val m = state.mood
        if (m == Mood.HAPPY || m == Mood.EAT || m == Mood.PLAY) {
            delay(if (m == Mood.HAPPY) 3200 else 4200)
            if (state.mood == m) state.mood = Mood.IDLE
        }
    }
    val bubble = state.bubble
    LaunchedEffect(bubble) {
        if (bubble != null) {
            delay(if (bubble.answers.isEmpty()) 5_000 else 14_000)
            if (state.bubble === bubble) state.bubble = null
        }
    }

    Row(modifier.padding(start = 6.dp, bottom = 4.dp), verticalAlignment = Alignment.Bottom) {
        Box(
            Modifier.clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                state.touch()
                state.cheer(listOf("Хи-хи, щекотно!", "Я тут! 🐷", "Копим дальше?").random())
            }
        ) { PigMascot(state.mood, Modifier.size(96.dp, 84.dp)) }

        if (bubble != null) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                shadowElevation = 4.dp,
                modifier = Modifier.widthIn(max = 190.dp).padding(bottom = 18.dp)
            ) {
                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(bubble.text, fontSize = 14.sp)
                    if (bubble.answers.isNotEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            bubble.answers.forEach { a ->
                                AssistChip(
                                    onClick = {
                                        state.touch()
                                        state.bubble = null
                                        val r = a.reaction
                                        if (r != null) state.say(r, a.mood)
                                        else if (a.mood != null) state.mood = a.mood
                                        if (a.openDeposit) onOpenDeposit()
                                    },
                                    label = { Text(a.label, fontSize = 12.sp) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PigMascot(mood: Mood, modifier: Modifier = Modifier) {
    val tr = rememberInfiniteTransition(label = "pig")
    val t by tr.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing)),
        label = "t"
    )
    val blink by tr.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3600, easing = LinearEasing)),
        label = "blink"
    )
    Box(modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) { drawPig(mood, t, blink) }
        when (mood) {
            Mood.HAPPY -> Text(
                "❤️",
                Modifier
                    .align(Alignment.TopEnd)
                    .offset { IntOffset(0, (-t * 30.dp.toPx()).toInt()) }
                    .graphicsLayer { alpha = 1f - t },
                fontSize = 20.sp
            )
            Mood.SLEEP -> Text(
                "💤",
                Modifier
                    .align(Alignment.TopEnd)
                    .offset { IntOffset(0, (-t * 24.dp.toPx()).toInt()) }
                    .graphicsLayer { alpha = 1f - t },
                fontSize = 18.sp
            )
            Mood.EAT -> Text(
                "🍎",
                Modifier
                    .align(Alignment.CenterEnd)
                    .offset {
                        val k = (t * 2f) % 1f
                        IntOffset((-2).dp.roundToPx(), (-(1f - k) * 34.dp.toPx() + 10.dp.toPx()).toInt())
                    }
                    .graphicsLayer {
                        val k = (t * 2f) % 1f
                        alpha = 1f - k * k
                    },
                fontSize = 18.sp
            )
            Mood.PLAY -> Text(
                "⚽",
                Modifier
                    .align(Alignment.BottomStart)
                    .offset { IntOffset(0, (-abs(sin(t * PI.toFloat())) * 34.dp.toPx()).toInt()) },
                fontSize = 18.sp
            )
            Mood.IDLE -> {}
        }
    }
}

private fun DrawScope.drawPig(mood: Mood, t: Float, blink: Float) {
    val w = size.width
    val h = size.height
    val tau = (2 * PI).toFloat()
    val wave = sin(t * tau)
    val hop = if (mood == Mood.HAPPY) abs(wave) * h * .10f
              else if (mood == Mood.PLAY) abs(wave) * h * .06f else 0f
    val bob = if (mood == Mood.SLEEP) sin(t * tau) * h * .012f else 0f
    val cx = w * .5f
    val cy = h * .58f - hop + bob
    val bodyTop = cy - h * .36f
    val skin = Color(0xFFFFC7C4)
    val skinLight = Color(0xFFFFE5DC)
    val skinShade = Color(0xFFF39A9E)
    val earInner = Color(0xFFE97880)
    val ink = Color(0xFF29364A)

    // Soft ground shadow and tiny feet
    val shadowScale = 1f - hop / (h * .7f)
    drawOval(Color(0x1E243B5A), Offset(cx - w*.27f*shadowScale, h*.91f),
        Size(w*.54f*shadowScale, h*.055f))
    drawRoundRect(skinShade, Offset(cx-w*.19f, cy+h*.23f), Size(w*.15f,h*.16f),
        CornerRadius(w*.07f))
    drawRoundRect(skinShade, Offset(cx+w*.04f, cy+h*.23f), Size(w*.15f,h*.16f),
        CornerRadius(w*.07f))

    // Ears sit behind the head
    val leftEar = Path().apply {
        moveTo(cx-w*.28f, bodyTop+h*.20f)
        quadraticTo(cx-w*.49f, bodyTop-h*.15f, cx-w*.34f, bodyTop-h*.27f)
        quadraticTo(cx-w*.18f, bodyTop-h*.30f, cx-w*.13f, bodyTop+h*.12f)
        close()
    }
    val rightEar = Path().apply {
        moveTo(cx+w*.28f, bodyTop+h*.20f)
        quadraticTo(cx+w*.49f, bodyTop-h*.15f, cx+w*.34f, bodyTop-h*.27f)
        quadraticTo(cx+w*.18f, bodyTop-h*.30f, cx+w*.13f, bodyTop+h*.12f)
        close()
    }
    drawPath(leftEar, skinShade)
    drawPath(rightEar, skinShade)
    drawOval(earInner, Offset(cx-w*.39f, bodyTop-h*.17f), Size(w*.16f,h*.29f))
    drawOval(earInner, Offset(cx+w*.23f, bodyTop-h*.17f), Size(w*.16f,h*.29f))

    // Round, plush body/head with soft highlight
    drawOval(brush = Brush.verticalGradient(listOf(skinLight, skin, Color(0xFFF7AEB0))),
        topLeft = Offset(cx-w*.39f, bodyTop-h*.02f), size = Size(w*.78f,h*.70f))
    drawOval(Color(0x22FFFFFF), Offset(cx-w*.24f, bodyTop+h*.02f),
        Size(w*.30f,h*.18f))

    // Cheeks
    drawOval(Color(0x55F06F83), Offset(cx-w*.29f, cy-h*.02f), Size(w*.13f,h*.10f))
    drawOval(Color(0x55F06F83), Offset(cx+w*.16f, cy-h*.02f), Size(w*.13f,h*.10f))

    // Symmetrical glossy eyes
    val eyeY = cy-h*.105f
    val eyeClosed = mood == Mood.SLEEP || blink > .965f
    listOf(cx-w*.145f, cx+w*.145f).forEach { ex ->
        if (eyeClosed || mood == Mood.HAPPY) {
            drawArc(ink, 200f, 140f, false,
                Offset(ex-w*.045f, eyeY-h*.025f), Size(w*.09f,h*.075f),
                style = Stroke(width=w*.018f, cap=StrokeCap.Round))
        } else {
            drawOval(ink, Offset(ex-w*.036f,eyeY-h*.052f), Size(w*.072f,h*.105f))
            drawCircle(Color.White, w*.012f, Offset(ex+w*.012f,eyeY-h*.025f))
        }
    }

    // Centered snout, with two nostrils
    val chew = if (mood == Mood.EAT) 1f + .10f*sin(t*tau*4f) else 1f
    val snoutW = w*.34f
    val snoutH = h*.205f*chew
    val snoutY = cy+h*.055f
    drawOval(Color(0xFFE9959B), Offset(cx-snoutW/2f,snoutY-snoutH/2f),
        Size(snoutW,snoutH))
    drawOval(Color(0xFFFFB6B7), Offset(cx-snoutW*.43f,snoutY-snoutH*.40f),
        Size(snoutW*.86f,snoutH*.55f))
    drawOval(Color(0xFFB94D60), Offset(cx-w*.075f,snoutY-h*.025f),
        Size(w*.035f,h*.075f))
    drawOval(Color(0xFFB94D60), Offset(cx+w*.04f,snoutY-h*.025f),
        Size(w*.035f,h*.075f))

    // Small smile beneath the snout
    if (mood != Mood.SLEEP) {
        drawArc(ink, 15f, 150f, false,
            Offset(cx-w*.10f,cy+h*.13f), Size(w*.20f,h*.11f),
            style=Stroke(width=w*.018f,cap=StrokeCap.Round))
    }
}

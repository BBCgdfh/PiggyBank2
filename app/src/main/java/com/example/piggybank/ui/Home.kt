@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.piggybank.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.piggybank.data.Deposit
import com.example.piggybank.data.Goal
import com.example.piggybank.data.levelInfo

private val Ink = Color(0xFF172B4D)
private val Pink = Color(0xFF3478F6)
private val Purple = Color(0xFF3478F6)
private val SoftLilac = Color(0xFFEAF3FF)
private val Mint = Color(0xFFBDEEDC)

@Composable
fun HomeScreen(
    goals: List<Goal>,
    totals: Map<Long, Long>,
    deposits: List<Deposit>,
    reveal: Boolean,
    onDeposit: (Goal) -> Unit,
    onWithdraw: (Goal) -> Unit,
    onDelete: (Goal) -> Unit,
    onAdd: () -> Unit,
    coins: Int = 0,
    points: Int = 0,
    onOpenPet: () -> Unit = {},
    onOpenQuests: () -> Unit = {},
    onShare: (Goal) -> Unit = {},
    onPopular: () -> Unit = {}
) {
    var toDelete by remember { mutableStateOf<Goal?>(null) }
    val streak = remember(deposits) { streakOf(deposits) }
    val paused = remember(deposits) { isStreakPaused(deposits) }
    val totalSaved = remember(deposits) { deposits.sumOf { it.amount }.coerceAtLeast(0L) }
    val level = levelInfo(points)
    val xpProgress = (level.into.toFloat() / level.need).coerceIn(0f, 1f)

    LazyColumn(
        Modifier.fillMaxSize().background(Color(0xFFF3F7FF)),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("ТВОЯ КОПИЛКА", color = Color(0xFF71829D), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Text("Привет, копилкин!", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                }
                Surface(color = Color(0xFFE3F0FF), shape = RoundedCornerShape(18.dp)) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("🔥", fontSize = 17.sp)
                        Spacer(Modifier.width(5.dp))
                        Text(if (paused) "$streak дн. ⏸" else "$streak дн.", color = Color(0xFF2868D8), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item {
            Card(
                onClick = onOpenPet,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF3478F6), Color(0xFF69B5FF), Color(0xFF9BCFFF)))).padding(18.dp)) {
                    Column(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.Top) {
                            Column(Modifier.weight(1f)) {
                                Text("ТВОЙ ДРУГ", color = Color.White.copy(alpha = .82f), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.4.sp)
                                Text("Пинки ждёт тебя!", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                                Text("Загляни к питомцу и получи заряд мотивации", color = Color.White.copy(alpha = .9f), fontSize = 12.sp, lineHeight = 17.sp)
                                Spacer(Modifier.height(12.dp))
                                Surface(color = Color.White.copy(alpha = .92f), shape = RoundedCornerShape(50)) {
                                    Text("Открыть питомца  →", Modifier.padding(horizontal = 13.dp, vertical = 8.dp), color = Color(0xFF2868D8), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Box(Modifier.size(112.dp), contentAlignment = Alignment.Center) {
                                PigMascot(Mood.HAPPY, Modifier.size(112.dp))
                                Text("✨", Modifier.align(Alignment.TopEnd), fontSize = 23.sp)
                                Text("❤️", Modifier.align(Alignment.BottomStart), fontSize = 21.sp)
                            }
                        }
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryTile("💰", "Накоплено", rub(totalSaved), Modifier.weight(1f), Color(0xFFE2F4FF))
                SummaryTile("🪙", "Монетки", "$coins", Modifier.weight(1f), Color(0xFFE8F3FF))
                SummaryTile("⭐", "Опыт", "$points XP", Modifier.weight(1f), Color(0xFFE5F0FF))
            }
        }
        item {
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("ТВОЙ УРОВЕНЬ", color = Color(0xFF71829D), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                            Text("Уровень ${level.level} · ${level.title}", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("⭐", fontSize = 26.sp)
                    }
                    LinearProgressIndicator(progress = { xpProgress }, modifier = Modifier.fillMaxWidth().height(9.dp).clip(CircleShape), color = Purple, trackColor = SoftLilac)
                    Text("${level.into} / ${level.need} XP до следующего уровня", color = Color(0xFF71829D), fontSize = 11.sp)
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Мои цели", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                TextButton(onClick = onPopular) { Text("⭐ Идеи") }
                TextButton(onClick = onAdd) { Text("＋ Добавить") }
            }
        }
        if (goals.isEmpty()) {
            item { NewGoalCard(onAdd) }
        } else {
            items(goals, key = { it.id }) { g ->
                GoalCard(
                    goal = g, total = totals[g.id] ?: 0L, reveal = reveal,
                    onDeposit = { onDeposit(g) }, onWithdraw = { onWithdraw(g) }, onDelete = { toDelete = g }, onShare = { onShare(g) }
                )
            }
        }
        item {
            Card(onClick = onOpenQuests, shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF29223D))) {
                Row(Modifier.fillMaxWidth().padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("МИССИЯ ДНЯ", color = Color(0xFFFFC6DD), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                        Text("Сделай шаг к мечте", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Выполни задание и забери награду", color = Color(0xFFD8D0E5), fontSize = 12.sp)
                    }
                    Text("🎯", fontSize = 42.sp)
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFE7F7F1))) {
                Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("🌱", fontSize = 29.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Маленькие шаги работают", color = Color(0xFF275C4A), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Даже небольшое пополнение приближает тебя к цели.", color = Color(0xFF4F7568), fontSize = 11.sp)
                    }
                }
            }
        }
    }

    toDelete?.let { g ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Удалить цель?") },
            text = { Text("«${g.title}» и вся её история пополнений будут удалены.") },
            confirmButton = { TextButton(onClick = { onDelete(g); toDelete = null }) { Text("Удалить") } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Отмена") } }
        )
    }
}

@Composable
private fun SummaryTile(emoji: String, title: String, value: String, modifier: Modifier, color: Color) {
    Card(modifier, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = color)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(emoji, fontSize = 21.sp)
            Text(value, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(title, color = Color(0xFF766E80), fontSize = 10.sp, maxLines = 1)
        }
    }
}

@Composable
private fun NewGoalCard(onAdd: () -> Unit) {
    Card(onClick = onAdd, shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text("🎯", fontSize = 48.sp)
            Text("У каждой мечты есть цена", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Создай первую цель и начни свой путь накоплений.", color = Color(0xFF71829D), fontSize = 13.sp)
            Button(onClick = onAdd, shape = RoundedCornerShape(16.dp)) { Text("＋ Создать цель") }
        }
    }
}

@Composable
private fun GoalCard(
    goal: Goal,
    total: Long,
    reveal: Boolean,
    onDeposit: () -> Unit,
    onWithdraw: () -> Unit,
    onDelete: () -> Unit,
    onShare: () -> Unit = {}
) {
    val progress = (total.toFloat() / goal.target).coerceIn(0f, 1f)
    val anim by animateFloatAsState(progress, tween(900), label = "goal-progress")
    var menu by remember { mutableStateOf(false) }
    Card(shape = RoundedCornerShape(25.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(13.dp)) {
            Box {
                GoalImage(goal, anim, reveal, Modifier.fillMaxWidth().height(154.dp).clip(RoundedCornerShape(19.dp)))
                Surface(Modifier.align(Alignment.TopStart).padding(10.dp), shape = RoundedCornerShape(50), color = Color.White.copy(alpha = .92f)) {
                    Text("${(anim * 100).toInt()}%", Modifier.padding(horizontal = 11.dp, vertical = 6.dp), color = Purple, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                }
                Box(Modifier.align(Alignment.TopEnd).padding(3.dp)) {
                    TextButton(onClick = { menu = true }) { Text("⋮", color = Color.White, fontSize = 22.sp) }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        DropdownMenuItem(text = { Text("👥 Сделать общей с друзьями") }, onClick = { menu = false; onShare() })
                        DropdownMenuItem(text = { Text("Удалить цель") }, onClick = { menu = false; onDelete() })
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${goal.title} ${goal.emoji}", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                Text(if (total >= goal.target) "🏆" else "✨", fontSize = 22.sp)
            }
            Text(if (total >= goal.target) "Мечта исполнена!" else "Осталось ${rub(goal.target - total)}", color = Color(0xFF71829D), fontSize = 12.sp)
            val due = goal.dueAt
            if (due != null && total < goal.target) {
                val pace = paceFor(goal.target - total, due)
                if (pace != null && pace.daysLeft > 0) {
                    Text("⏳ до ${fmtDate(due)} · ещё ${pace.daysLeft} дн.", color = Color(0xFF71829D), fontSize = 12.sp)
                    Text(
                        "Нужно откладывать: ${rub(pace.perDay)}/день · ${rub(pace.perWeek)}/нед · ${rub(pace.perMonth)}/мес",
                        color = Purple, fontSize = 12.sp, fontWeight = FontWeight.SemiBold
                    )
                } else {
                    Text("⏳ срок вышел (${fmtDate(due)}), но цель ещё можно достичь", color = Color(0xFFC62828), fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(9.dp))
            LinearProgressIndicator(progress = { anim }, modifier = Modifier.fillMaxWidth().height(9.dp).clip(CircleShape), color = Pink, trackColor = Color(0xFFE5EFFB))
            Spacer(Modifier.height(7.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (reveal) rub(total) else "•••••", color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.weight(1f))
                Text("из ${if (reveal) rub(goal.target) else "•••••"}", color = Color(0xFF71829D), fontSize = 12.sp)
            }
            Spacer(Modifier.height(11.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Button(onClick = onDeposit, modifier = Modifier.weight(1f).height(45.dp), shape = RoundedCornerShape(14.dp)) { Text("＋ Пополнить") }
                OutlinedButton(onClick = onWithdraw, enabled = total > 0, modifier = Modifier.height(45.dp), shape = RoundedCornerShape(14.dp)) { Text("Снять") }
            }
        }
    }
}

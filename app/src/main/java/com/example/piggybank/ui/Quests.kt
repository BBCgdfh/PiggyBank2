package com.example.piggybank.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.piggybank.data.Deposit
import com.example.piggybank.data.Items
import java.time.LocalDate
import java.time.temporal.IsoFields

enum class Period(val label: String, val tier: Int) {
    DAY("Сегодня", 0), WEEK("На этой неделе", 1), MONTH("В этом месяце", 2)
}

class Quest(
    val id: String, val period: Period, val emoji: String, val title: String,
    val target: Long, val progress: Long, val points: Int, val key: String,
    val claimed: Boolean, val money: Boolean
) { val done: Boolean get() = progress >= target }

private fun weekKey(d: LocalDate) = "${d.get(IsoFields.WEEK_BASED_YEAR)}-W${d.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)}"
private fun monthKey(d: LocalDate) = "${d.year}-${d.monthValue}"

fun buildQuests(deposits: List<Deposit>, claimed: Set<String>, unit: Long, leader: Boolean = false): List<Quest> {
    val today = LocalDate.now()
    val pos = deposits.filter { it.amount > 0 }
    val dk = today.toString(); val wk = weekKey(today); val mk = monthKey(today)
    val day = pos.filter { dateOf(it.createdAt) == today }
    val week = pos.filter { weekKey(dateOf(it.createdAt)) == wk }
    val month = pos.filter { monthKey(dateOf(it.createdAt)) == mk }
    val small = maxOf(1L, unit / 4)
    val streak = streakOf(deposits)
    fun q(id: String, p: Period, emoji: String, title: String, target: Long, progress: Long, points: Int, money: Boolean): Quest {
        val pk = when (p) { Period.DAY -> dk; Period.WEEK -> wk; Period.MONTH -> mk }
        val key = "$id@$pk"
        return Quest(id, p, emoji, title, target, progress, points, key, key in claimed, money)
    }
    return listOf(
        q("d_any", Period.DAY, "✅", "Пополни копилку сегодня", 1, day.size.toLong(), 10, false),
        q("d_small", Period.DAY, "☕", "Отложи сдачу: ${rub(small)}", small, day.sumOf { it.amount }, 15, true),
        q("w_sum", Period.WEEK, "💰", "Пополни на ${rub(unit)} за неделю", unit, week.sumOf { it.amount }, 50, true),
        q("w_cnt", Period.WEEK, "📅", "Сделай 3 пополнения за неделю", 3, week.size.toLong(), 40, false),
        q("w_days", Period.WEEK, "🗓️", "Пополняй в 4 разных дня недели", 4, week.map { dateOf(it.createdAt) }.toSet().size.toLong(), 70, false),
        q("w_leader", Period.WEEK, "👑", "Будь первым в рейтинге друзей", 1, if (leader) 1 else 0, 80, false),
        q("m_sum", Period.MONTH, "🏦", "Пополни на ${rub(unit * 5)} за месяц", unit * 5, month.sumOf { it.amount }, 200, true),
        q("m_cnt", Period.MONTH, "📈", "Сделай 12 пополнений за месяц", 12, month.size.toLong(), 150, false),
        q("m_streak", Period.MONTH, "⚡", "Серия 7 дней подряд", 7, minOf(streak, 7).toLong(), 120, false)
    )
}

@Composable
fun QuestsScreen(quests: List<Quest>, points: Int, owned: Int, onClaim: (Quest) -> Unit, onCollection: () -> Unit) {
    val doneCount = quests.count { it.done }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF3F7FF)),
        contentPadding = PaddingValues(start = 18.dp, top = 16.dp, end = 18.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("ТВОИ МИССИИ", color = Color(0xFF71829D), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Text("Задания", color = Color(0xFF172B4D), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                }
                Card(onClick = onCollection, shape = RoundedCornerShape(15.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFE5F0FF))) {
                    Text("🎁 $owned/${Items.size}", Modifier.padding(horizontal = 12.dp, vertical = 10.dp), color = Color(0xFF2868D8), fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(25.dp), colors = CardDefaults.cardColors(containerColor = Color.Transparent)) {
                Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF3478F6), Color(0xFF75B9FF)))).padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("ТВОЙ ПРОГРЕСС", color = Color.White.copy(alpha = .8f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                            Text("Каждый шаг имеет значение", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Text("🎁", fontSize = 38.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("$doneCount из ${quests.size} заданий выполнено", color = Color.White, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Text("⭐ $points XP", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    LinearProgressIndicator(progress = { doneCount.toFloat() / quests.size.coerceAtLeast(1) }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape), color = Color.White, trackColor = Color.White.copy(alpha = .25f))
                }
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("ДОРОГА НАГРАД", color = Color(0xFF71829D), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp)
                        Spacer(Modifier.weight(1f))
                        Text("Следующая цель · ${((doneCount / 2) + 1) * 2} миссии", color = Color(0xFF3478F6), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        listOf("🎁" to "40 XP", "🧰" to "80 XP", "🏆" to "120 XP", "💎" to "160 XP").forEachIndexed { index, pair ->
                            val reached = points >= (index + 1) * 40
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                color = if (reached) Color(0xFFE5F0FF) else Color(0xFFF3F7FF)
                            ) {
                                Column(Modifier.padding(vertical = 9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(pair.first, fontSize = 23.sp)
                                    Text(pair.second, color = if (reached) Color(0xFF2868D8) else Color(0xFF71829D), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
        Period.entries.forEach { period ->
            item(key = "section_${period.name}") {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 5.dp)) {
                    Text(when (period) { Period.DAY -> "☀️"; Period.WEEK -> "🗓️"; Period.MONTH -> "🚀" }, fontSize = 20.sp)
                    Spacer(Modifier.width(8.dp))
                    Text(period.label, color = Color(0xFF1B3154), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
            items(quests.filter { it.period == period }, key = { it.key }) { quest -> QuestCard(quest, onClaim) }
        }
    }
}

@Composable
private fun QuestCard(q: Quest, onClaim: (Quest) -> Unit) {
    val shown = minOf(q.progress, q.target)
    val progress = (q.progress.toFloat() / q.target.coerceAtLeast(1L)).coerceIn(0f, 1f)
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(48.dp).background(Color(0xFFEAF3FF), RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) { Text(q.emoji, fontSize = 25.sp) }
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text(q.title, color = Color(0xFF1B3154), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Награда: +${q.points} XP · сундук наград", color = Color(0xFF71829D), fontSize = 11.sp)
                }
            }
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape), color = Color(0xFF4A91F7), trackColor = Color(0xFFE5EFFB))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (q.money) "${rub(shown)} / ${rub(q.target)}" else "$shown / ${q.target}", color = Color(0xFF71829D), fontSize = 11.sp, modifier = Modifier.weight(1f))
                when {
                    q.claimed -> Surface(color = Color(0xFFE3F6EC), shape = RoundedCornerShape(12.dp)) { Text("✓ Получено", Modifier.padding(horizontal = 12.dp, vertical = 8.dp), color = Color(0xFF28744F), fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                    q.done -> Button(onClick = { onClaim(q) }, shape = RoundedCornerShape(12.dp), contentPadding = PaddingValues(horizontal = 17.dp, vertical = 8.dp)) { Text("Открыть сундук 🎁") }
                    else -> Text("В процессе", color = Color(0xFF9A91A4), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.piggybank.ui

import android.Manifest
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import com.example.piggybank.PiggyViewModel
import com.example.piggybank.data.*
import com.example.piggybank.reminder.ReminderScheduler
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.ceil
import java.time.format.TextStyle as JTextStyle

private fun subTitle(k: String?): String = when (k) {
    "fame" -> "Зал славы"
    "habits" -> "Вредные привычки"
    "settings" -> "Настройки"
    "stats" -> "Статистика"
    "auto" -> "Автопополнение"
    "calc" -> "Калькулятор накоплений"
    "ach" -> "Достижения"
    "history" -> "История"
    else -> ""
}

@Composable
fun MoreScreen(
    vm: PiggyViewModel,
    goals: List<Goal>,
    totals: Map<Long, Long>,
    deposits: List<Deposit>,
    rules: List<AutoRule>,
    habits: List<Habit>,
    ui: UiSettings,
    onOpenPopular: () -> Unit = {}
) {
    val ctx = LocalContext.current
    var sub by rememberSaveable { mutableStateOf<String?>(null) }
    BackHandler(enabled = sub != null) { sub = null }

    if (sub == null) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Text("Больше", fontSize = 28.sp, fontWeight = FontWeight.Bold) }
            item { MenuCard("🕘", "История", "Все пополнения и снятия") { sub = "history" } }
            item { MenuCard("⭐", "Популярные цели", "Готовые идеи для копилки") { onOpenPopular() } }
            item { MenuCard("🏆", "Зал славы", "Твои финансовые победы") { sub = "fame" } }
            item { MenuCard("🚭", "Вредные привычки", "Откажись и сэкономь деньги") { sub = "habits" } }
            item { MenuCard("⚙️", "Настройки", "Тема, напоминания, оформление") { sub = "settings" } }
            item { MenuCard("📊", "Статистика", "Цифры и график пополнений") { sub = "stats" } }
            item { MenuCard("🔁", "Автопополнение", "Пополнения по расписанию") { sub = "auto" } }
            item { MenuCard("🧮", "Калькулятор накоплений", "Спланируй, сколько откладывать") { sub = "calc" } }
            item { MenuCard("🥇", "Достижения", "Прогресс и награды") { sub = "ach" } }
            item {
                MenuCard("📤", "Поделиться приложением", "Расскажи друзьям") {
                    val i = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "Я коплю на мечту в приложении «Копилка» 🐷")
                    }
                    ctx.startActivity(Intent.createChooser(i, null))
                }
            }
        }
    } else {
        Column(Modifier.fillMaxSize()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { sub = null }) { Text("←", fontSize = 22.sp) }
                Text(subTitle(sub), fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Box(Modifier.weight(1f).padding(bottom = 84.dp)) {
                when (sub) {
                    "fame" -> FameScreen(goals, totals, ui.reveal)
                    "habits" -> HabitsScreen(vm, habits)
                    "settings" -> SettingsScreen(vm, ui)
                    "stats" -> StatsScreen(goals, totals, deposits)
                    "auto" -> AutoScreen(vm, goals, rules)
                    "calc" -> CalcScreen(goals, totals)
                    "history" -> HistoryScreen(deposits, goals, { vm.deleteDeposit(it) }, showTitle = false)
                    "ach" -> AchievementsScreen(goals, totals, deposits)
                }
            }
        }
    }
}

@Composable
private fun MenuCard(emoji: String, title: String, subtitle: String, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(emoji, fontSize = 28.sp)
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
            }
            Text("›", fontSize = 24.sp)
        }
    }
}

// ------------------------------------------------------------- зал славы

@Composable
private fun FameScreen(goals: List<Goal>, totals: Map<Long, Long>, reveal: Boolean) {
    val done = goals.filter { (totals[it.id] ?: 0L) >= it.target }
    if (done.isEmpty()) {
        Text(
            "Пока пусто. Достигни первой цели, и она появится здесь 🏆",
            modifier = Modifier.fillMaxWidth().padding(32.dp), textAlign = TextAlign.Center
        )
        return
    }
    Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        done.forEach { g ->
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GoalImage(g, 1f, reveal, Modifier.size(64.dp), 30.sp)
                    Column {
                        Text("${g.title} ${g.emoji}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Накоплено ${rub(g.target)} 🏆")
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------------- привычки

@Composable
private fun HabitsScreen(vm: PiggyViewModel, habits: List<Habit>) {
    var name by remember { mutableStateOf("") }
    var cost by remember { mutableStateOf("") }
    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Откажись от привычки и смотри, сколько денег остаётся у тебя.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("🚬 Сигареты", "☕ Кофе на вынос", "🍟 Фастфуд", "🥤 Газировка", "🍺 Алкоголь").forEach {
                AssistChip(onClick = { name = it }, label = { Text(it) })
            }
        }
        OutlinedTextField(name, { name = it.take(30) }, label = { Text("От чего отказываешься") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(
            cost, { cost = it.filter(Char::isDigit).take(7) }, label = { Text("Сколько тратил в день, ${Currency.info.symbol}") },
            singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = { vm.addHabit(name.trim(), cost.toLong()); name = ""; cost = "" },
            enabled = name.isNotBlank() && (cost.toLongOrNull() ?: 0L) > 0L,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Начать") }
        habits.forEach { h ->
            val days = ChronoUnit.DAYS.between(dateOf(h.startedAt), LocalDate.now()) + 1
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(h.name, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text("День $days · сэкономлено ${rub(days * h.costPerDay)}")
                    }
                    TextButton(onClick = { vm.deleteHabit(h.id) }) { Text("✕") }
                }
            }
        }
    }
}

// ------------------------------------------------------------- настройки

@Composable
private fun SettingsScreen(vm: PiggyViewModel, ui: UiSettings) {
    val ctx = LocalContext.current
    val saved = remember { Prefs.load(ctx) }
    var enabled by remember { mutableStateOf(saved.enabled) }
    var tone by remember { mutableStateOf(saved.tone) }
    val ts = rememberTimePickerState(saved.hour, saved.minute, true)
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Тема", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Как в системе", "Светлая", "Тёмная").forEachIndexed { i, n ->
                FilterChip(selected = ui.theme == i, onClick = { vm.setTheme(i) }, label = { Text(n) })
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Проявлять картинку цели по мере накопления", Modifier.weight(1f))
            Switch(checked = ui.reveal, onCheckedChange = { vm.setReveal(it) })
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Показывать персонажа внизу экрана", Modifier.weight(1f))
            Switch(checked = ui.mascot, onCheckedChange = { vm.setMascot(it) })
        }
        Text("Валюта", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Currencies.forEachIndexed { i, c ->
                FilterChip(selected = ui.currency == i, onClick = { vm.setCurrency(i) }, label = { Text("${c.symbol} ${c.code}") })
            }
        }
        Text(
            "Меняется только обозначение валюты, суммы не пересчитываются.",
            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        HorizontalDivider()
        Text("Напоминания", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Напоминать каждый день", Modifier.weight(1f))
            Switch(checked = enabled, onCheckedChange = {
                enabled = it
                if (it && Build.VERSION.SDK_INT >= 33) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
            })
        }
        if (enabled) {
            TimeInput(state = ts)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Tone.entries.forEach { t ->
                    FilterChip(selected = tone == t, onClick = { tone = t }, label = { Text(t.label) })
                }
            }
        }
        Button(
            onClick = {
                val s = ReminderSettings(enabled, ts.hour, ts.minute, tone)
                Prefs.save(ctx, s)
                if (enabled) ReminderScheduler.schedule(ctx, s.hour, s.minute) else ReminderScheduler.cancel(ctx)
                Toast.makeText(ctx, "Сохранено", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Сохранить напоминание") }
    }
}

// ------------------------------------------------------------- статистика

@Composable
private fun StatsScreen(goals: List<Goal>, totals: Map<Long, Long>, deposits: List<Deposit>) {
    val saved = deposits.sumOf { it.amount }
    val completed = goals.count { (totals[it.id] ?: 0L) >= it.target }
    val pos = deposits.filter { it.amount > 0 }
    val avg = if (pos.isEmpty()) 0L else pos.sumOf { it.amount } / pos.size
    val days = (6 downTo 0).map { LocalDate.now().minusDays(it.toLong()) }
    val sums = days.map { d -> pos.filter { dateOf(it.createdAt) == d }.sumOf { it.amount } }
    val barColor = MaterialTheme.colorScheme.primary

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatRow("Всего накоплено", rub(saved))
        StatRow("Целей", "${goals.size}")
        StatRow("Достигнуто", "$completed")
        StatRow("Пополнений", "${pos.size}")
        StatRow("Средняя сумма пополнения", rub(avg))
        Text("Пополнения за 7 дней", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(top = 8.dp))
        Canvas(Modifier.fillMaxWidth().height(140.dp)) {
            val max = (sums.maxOrNull() ?: 0L).coerceAtLeast(1L)
            val w = size.width / (sums.size * 2f)
            sums.forEachIndexed { i, v ->
                val h = (size.height * v.toFloat() / max).coerceAtLeast(4f)
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(w * (2 * i) + w / 2f, size.height - h),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(8f, 8f)
                )
            }
        }
        Row(Modifier.fillMaxWidth()) {
            days.forEach { d ->
                Text(
                    d.dayOfWeek.getDisplayName(JTextStyle.SHORT, Locale("ru")),
                    modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, Modifier.weight(1f))
            Text(value, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        }
    }
}

// ------------------------------------------------------------- автопополнение

private fun periodName(d: Int): String = when (d) {
    1 -> "каждый день"
    7 -> "раз в неделю"
    14 -> "раз в 2 недели"
    30 -> "раз в месяц"
    else -> "раз в $d дн."
}

@Composable
private fun AutoScreen(vm: PiggyViewModel, goals: List<Goal>, rules: List<AutoRule>) {
    if (goals.isEmpty()) {
        Text("Сначала создай цель 🎯", modifier = Modifier.fillMaxWidth().padding(32.dp), textAlign = TextAlign.Center)
        return
    }
    var goalId by remember { mutableLongStateOf(goals.first().id) }
    var amount by remember { mutableStateOf("") }
    var period by remember { mutableIntStateOf(7) }
    val sel = if (goals.any { it.id == goalId }) goalId else goals.first().id

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Приложение само запишет пополнение по расписанию. Это только учёт: деньги не переводятся, " +
                "автоперевод настрой в своём банке.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text("Цель", fontWeight = FontWeight.Bold)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            goals.forEach { g ->
                FilterChip(selected = sel == g.id, onClick = { goalId = g.id }, label = { Text("${g.emoji} ${g.title}") })
            }
        }
        OutlinedTextField(
            amount, { amount = it.filter(Char::isDigit).take(9) }, label = { Text("Сумма, ${Currency.info.symbol}") },
            singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth()
        )
        Text("Как часто", fontWeight = FontWeight.Bold)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(1, 7, 14, 30).forEach { d ->
                FilterChip(selected = period == d, onClick = { period = d }, label = { Text(periodName(d)) })
            }
        }
        Button(
            onClick = { vm.addRule(sel, amount.toLong(), period); amount = "" },
            enabled = (amount.toLongOrNull() ?: 0L) > 0L,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Добавить правило") }
        HorizontalDivider()
        rules.forEach { r ->
            val g = goals.find { it.id == r.goalId }
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${g?.emoji ?: ""} ${g?.title ?: "Цель"}", fontWeight = FontWeight.Bold)
                        Text("${rub(r.amount)} · ${periodName(r.periodDays)}")
                        Text("Следующее: ${fmtDate(r.nextAt)}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = { vm.deleteRule(r.id) }) { Text("✕") }
                }
            }
        }
    }
}

// ------------------------------------------------------------- калькулятор

@Composable
private fun CalcScreen(goals: List<Goal>, totals: Map<Long, Long>) {
    var target by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf("") }
    var term by remember { mutableStateOf("6") }
    var unit by remember { mutableIntStateOf(2) }
    var monthly by remember { mutableStateOf("") }

    val t = target.toLongOrNull() ?: 0L
    val s = saved.toLongOrNull() ?: 0L
    val n = term.toLongOrNull() ?: 0L
    val m = monthly.toLongOrNull() ?: 0L
    val remaining = (t - s).coerceAtLeast(0L)
    val today = LocalDate.now()
    val end = when (unit) {
        0 -> today.plusDays(n)
        1 -> today.plusWeeks(n)
        2 -> today.plusMonths(n)
        else -> today.plusYears(n)
    }
    val days = ChronoUnit.DAYS.between(today, end).coerceAtLeast(1L)

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (goals.isNotEmpty()) {
            Text("Взять из цели", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                goals.forEach { g ->
                    AssistChip(
                        onClick = {
                            target = g.target.toString()
                            saved = (totals[g.id] ?: 0L).coerceAtLeast(0L).toString()
                        },
                        label = { Text("${g.emoji} ${g.title}") }
                    )
                }
            }
        }
        OutlinedTextField(
            target, { target = it.filter(Char::isDigit).take(12) }, label = { Text("Какую сумму нужно набрать, ${Currency.info.symbol}") },
            singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            saved, { saved = it.filter(Char::isDigit).take(12) }, label = { Text("Уже накоплено, ${Currency.info.symbol}") },
            singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            term, { term = it.filter(Char::isDigit).take(3) }, label = { Text("Срок") },
            singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("дней", "недель", "месяцев", "лет").forEachIndexed { i, name ->
                FilterChip(selected = unit == i, onClick = { unit = i }, label = { Text(name) })
            }
        }
        if (t > 0 && n > 0) {
            if (remaining == 0L) {
                Text("Нужная сумма уже накоплена 🎉", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            } else {
                val perDay = (remaining + days - 1) / days
                val perWeek = minOf(remaining, ceil(remaining / (days / 7.0)).toLong())
                val perMonth = minOf(remaining, ceil(remaining / (days / 30.4375)).toLong())
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "Чтобы набрать ${rub(t)} к ${end.format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy"))}, откладывай:",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text("${rub(perDay)} в день", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text("${rub(perWeek)} в неделю", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text("${rub(perMonth)} в месяц", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text("Осталось набрать: ${rub(remaining)}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        HorizontalDivider()
        OutlinedTextField(
            monthly, { monthly = it.filter(Char::isDigit).take(9) }, label = { Text("Или: сколько откладываю в месяц, ${Currency.info.symbol}") },
            singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth()
        )
        if (remaining > 0 && m > 0) {
            Text("Накоплю за ${(remaining + m - 1) / m} мес.", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// ------------------------------------------------------------- достижения

private class Ach(val emoji: String, val title: String, val desc: String, val done: Boolean)

@Composable
private fun AchievementsScreen(goals: List<Goal>, totals: Map<Long, Long>, deposits: List<Deposit>) {
    val pos = deposits.filter { it.amount > 0 }
    val saved = pos.sumOf { it.amount }
    val streak = streakOf(deposits)
    val completed = goals.count { (totals[it.id] ?: 0L) >= it.target }
    val list = listOf(
        Ach("🌱", "Первый шаг", "Сделай первое пополнение", pos.isNotEmpty()),
        Ach("🔟", "Десятка", "10 пополнений", pos.size >= 10),
        Ach("🔥", "Серия 3 дня", "Пополняй 3 дня подряд", streak >= 3),
        Ach("⚡", "Серия 7 дней", "Пополняй неделю подряд", streak >= 7),
        Ach("💵", rub(10_000), "Накопи всего ${rub(10_000)}", saved >= 10_000),
        Ach("💎", rub(100_000), "Накопи всего ${rub(100_000)}", saved >= 100_000),
        Ach("🎯", "Мечтатель", "Создай 3 цели", goals.size >= 3),
        Ach("🏆", "Цель достигнута", "Накопи на первую цель полностью", completed >= 1)
    )
    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Получено ${list.count { it.done }} из ${list.size}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        list.forEach { a ->
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(if (a.done) a.emoji else "🔒", fontSize = 28.sp)
                    Column(Modifier.weight(1f)) {
                        Text(a.title, fontWeight = FontWeight.Bold)
                        Text(a.desc, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (a.done) Text("✓", fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

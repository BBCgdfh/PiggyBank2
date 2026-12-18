@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.piggybank.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.piggybank.online.BoardRow
import com.example.piggybank.online.GoalDetail
import com.example.piggybank.online.Msg
import com.example.piggybank.online.OnlineUi
import com.example.piggybank.online.SDeposit
import com.example.piggybank.online.SharedGoal
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private fun shortTime(ms: Long): String =
    Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd.MM HH:mm"))

@Composable
fun FriendsScreen(
    state: OnlineUi,
    onRefresh: () -> Unit,
    onAddFriend: (String) -> Unit,
    onCreateShared: (String, String, Long, Int) -> Unit,
    onOpenGoal: (SharedGoal) -> Unit,
    onDismissNotice: () -> Unit
) {
    val ctx = LocalContext.current
    var code by remember { mutableStateOf("") }
    var showCreate by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Друзья", fontSize = 28.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = onRefresh) { Text(if (state.loading) "⏳" else "🔄", fontSize = 20.sp) }
            }
        }
        val err = state.error
        if (err != null) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Text("⚠️ $err", Modifier.padding(12.dp))
                }
            }
        }
        val notice = state.notice
        if (notice != null) {
            item {
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(notice, Modifier.weight(1f))
                        TextButton(onClick = onDismissNotice) { Text("✕") }
                    }
                }
            }
        }
        if (!state.connected) {
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (state.loading) "Подключаемся к серверу…" else "Нет подключения к серверу")
                        Button(onClick = onRefresh) { Text("Повторить") }
                    }
                }
            }
        } else {
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Твой код друга", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(state.code, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = {
                                val cm = ctx.getSystemService(ClipboardManager::class.java)
                                cm.setPrimaryClip(ClipData.newPlainText("code", state.code))
                                Toast.makeText(ctx, "Скопировано", Toast.LENGTH_SHORT).show()
                            }) { Text("Копировать") }
                            OutlinedButton(onClick = {
                                val i = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "Копим вместе в приложении «Копилка» 🐷 Мой код друга: ${state.code}")
                                }
                                ctx.startActivity(Intent.createChooser(i, null))
                            }) { Text("Поделиться") }
                        }
                    }
                }
            }
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Добавить друга по коду", fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = code, onValueChange = { code = it.uppercase().take(8) },
                                singleLine = true, label = { Text("Код") },
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                                modifier = Modifier.weight(1f)
                            )
                            Button(onClick = { onAddFriend(code); code = "" }, enabled = code.length >= 4) { Text("Добавить") }
                        }
                    }
                }
            }
            item {
                Column(Modifier.padding(top = 4.dp)) {
                    Text("🏆 Рейтинг друзей", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(
                        "Призы здесь без реальных денег: награды, звания и задание 👑 для лидера недели.",
                        fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            itemsIndexed(state.board) { i, r -> BoardLine(i, r) }
            item {
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Общие цели", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(1f))
                    Button(onClick = { showCreate = true }) { Text("＋ Создать") }
                }
            }
            if (state.goals.isEmpty()) {
                item {
                    Text(
                        "Пока нет общих целей. Создай цель, пригласи друзей и копите вместе. Внутри цели есть чат.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            items(state.goals, key = { it.id }) { g ->
                Card(onClick = { onOpenGoal(g) }, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CoverArt(g.cover, Modifier.size(56.dp).clip(RoundedCornerShape(14.dp)), 26.sp)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${g.title} ${g.emoji}", fontWeight = FontWeight.Bold)
                            LinearProgressIndicator(
                                progress = { (g.total.toFloat() / g.target).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                            )
                            Text(
                                "${rub(g.total)} / ${rub(g.target)} · участников: ${g.members}",
                                fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreate) CreateSharedDialog(onDismiss = { showCreate = false }) { t, e, a, c ->
        onCreateShared(t, e, a, c)
        showCreate = false
    }
}

@Composable
private fun BoardLine(i: Int, r: BoardRow) {
    val medal = listOf("🥇", "🥈", "🥉").getOrNull(i) ?: "${i + 1}."
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (r.isMe) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(medal, fontSize = 20.sp, modifier = Modifier.width(34.dp))
            Text(r.avatar, fontSize = 24.sp)
            Column(Modifier.weight(1f)) {
                Text(if (r.isMe) "${r.nick} (ты)" else r.nick, fontWeight = FontWeight.Bold)
                Text("🏆 целей: ${r.goalsDone} · 🎁 наград: ${r.rewards}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("⭐ ${r.points}", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun CreateSharedDialog(onDismiss: () -> Unit, onCreate: (String, String, Long, Int) -> Unit) {
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var cover by remember { mutableIntStateOf(11) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Общая цель") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(title, { title = it.take(40) }, label = { Text("На что копим вместе?") }, singleLine = true)
                OutlinedTextField(
                    amount, { amount = it.filter(Char::isDigit).take(12) },
                    label = { Text("Сумма, ${Currency.info.symbol}") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Covers.forEachIndexed { i, c ->
                        FilterChip(selected = cover == i, onClick = { cover = i }, label = { Text(c.emoji) })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onCreate(title.trim(), Covers[cover].emoji, amount.toLong(), cover) },
                enabled = title.isNotBlank() && (amount.toLongOrNull() ?: 0L) > 0L
            ) { Text("Создать") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

private class Feed(val key: String, val at: Long, val msg: Msg?, val dep: SDeposit?)

@Composable
fun SharedGoalScreen(
    goal: SharedGoal,
    detail: GoalDetail?,
    myId: String,
    friends: List<BoardRow>,
    onBack: () -> Unit,
    onPoll: () -> Unit,
    onDeposit: (Long, String) -> Unit,
    onSend: (String) -> Unit,
    onInvite: (String) -> Unit,
    onReact: (String, Boolean) -> Unit = { _, _ -> }
) {
    BackHandler(onBack = onBack)
    LaunchedEffect(goal.id) {
        while (true) {
            onPoll()
            delay(3000)
        }
    }
    val deposits = detail?.deposits.orEmpty()
    val members = detail?.members.orEmpty()
    val total = if (detail != null) deposits.sumOf { it.amount } else goal.total
    val progress = (total.toFloat() / goal.target).coerceIn(0f, 1f)
    val sums = deposits.groupBy { it.userId }.mapValues { (_, v) -> v.sumOf { it.amount } }
    val feed = remember(detail) {
        val list = mutableListOf<Feed>()
        detail?.messages?.forEach { list.add(Feed("m${it.id}", it.at, it, null)) }
        detail?.deposits?.forEachIndexed { i, d -> list.add(Feed("d${d.id}", d.at, null, d)) }
        list.sortedBy { it.at }
    }
    var text by remember { mutableStateOf("") }
    var showDeposit by remember { mutableStateOf(false) }
    var showInvite by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    LaunchedEffect(feed.size) {
        if (feed.isNotEmpty()) listState.animateScrollToItem(feed.size - 1)
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("←", fontSize = 22.sp) }
            Text("${goal.title} ${goal.emoji}", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Card(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp))
                )
                Text("${rub(total)} / ${rub(goal.target)}", fontWeight = FontWeight.Bold)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    members.values.sortedByDescending { sums[it.id] ?: 0L }.forEach { m ->
                        AssistChip(onClick = {}, label = { Text("${m.avatar} ${m.nick}: ${rub(sums[m.id] ?: 0L)}", fontSize = 12.sp) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { showDeposit = true }) { Text("＋ Пополнить") }
                    OutlinedButton(onClick = { showInvite = true }) { Text("👥 Пригласить") }
                }
            }
        }
        Text("💬 Чат", fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 16.dp, top = 10.dp, bottom = 4.dp))
        LazyColumn(
            Modifier.weight(1f).padding(horizontal = 12.dp),
            state = listState,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(feed, key = { it.key }) { f ->
                val m = f.msg
                val d = f.dep
                if (m != null) {
                    val mine = m.userId == myId
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (mine) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.widthIn(max = 280.dp)
                        ) {
                            Column(Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                if (!mine) {
                                    Text(
                                        members[m.userId]?.let { "${it.avatar} ${it.nick}" } ?: "Друг",
                                        fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(m.body)
                                Text(shortTime(m.at), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                } else if (d != null) {
                    val who = if (d.userId == myId) "Ты" else members[d.userId]?.nick ?: "Друг"
                    val ups = detail?.reactions?.get(d.id).orEmpty()
                    val mineReaction = myId in ups
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "💰 $who пополнил(а) на ${rub(d.amount)}" + if (d.note.isBlank()) "" else " · ${d.note}",
                            Modifier.fillMaxWidth(), textAlign = TextAlign.Center, fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FilterChip(
                            selected = mineReaction,
                            onClick = { onReact(d.id, mineReaction) },
                            label = { Text(if (ups.isEmpty()) "👏" else "👏 ${ups.size}", fontSize = 12.sp) }
                        )
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = text, onValueChange = { text = it.take(500) },
                placeholder = { Text("Сообщение…") }, maxLines = 3, modifier = Modifier.weight(1f)
            )
            TextButton(onClick = { onSend(text); text = "" }, enabled = text.isNotBlank()) { Text("➤", fontSize = 24.sp) }
        }
    }

    if (showDeposit) {
        var amount by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showDeposit = false },
            title = { Text("Пополнить общую цель") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        amount, { amount = it.filter(Char::isDigit).take(10) },
                        label = { Text("Сумма, ${Currency.info.symbol}") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(note, { note = it.take(80) }, label = { Text("Заметка") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { onDeposit(amount.toLong(), note.trim()); showDeposit = false },
                    enabled = (amount.toLongOrNull() ?: 0L) > 0L
                ) { Text("Пополнить") }
            },
            dismissButton = { TextButton(onClick = { showDeposit = false }) { Text("Отмена") } }
        )
    }
    if (showInvite) {
        val candidates = friends.filter { !it.isMe && it.id !in members.keys }
        AlertDialog(
            onDismissRequest = { showInvite = false },
            title = { Text("Пригласить друга") },
            text = {
                if (candidates.isEmpty()) {
                    Text("Некого приглашать: сначала добавь друзей по коду на вкладке «Друзья».")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        candidates.forEach { f ->
                            OutlinedButton(
                                onClick = { onInvite(f.id); showInvite = false },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("${f.avatar} ${f.nick}") }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showInvite = false }) { Text("Закрыть") } }
        )
    }
}

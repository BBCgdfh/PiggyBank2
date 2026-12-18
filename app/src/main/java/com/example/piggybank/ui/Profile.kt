package com.example.piggybank.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.piggybank.data.Claim
import com.example.piggybank.data.ClaimResult
import com.example.piggybank.data.Item
import com.example.piggybank.data.Items
import com.example.piggybank.data.UiSettings
import com.example.piggybank.data.levelInfo

@Composable
fun ProfileScreen(
    ui: UiSettings,
    points: Int,
    claimsCount: Int,
    kinds: Int,
    streak: Int,
    saved: Long,
    onNick: (String) -> Unit,
    onAvatar: (String) -> Unit,
    onCollection: () -> Unit
) {
    val lv = levelInfo(points)
    var editing by remember { mutableStateOf(false) }
    var nick by remember(ui.nick) { mutableStateOf(ui.nick) }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF3F7FF)),
        contentPadding = PaddingValues(start = 18.dp, top = 16.dp, end = 18.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("ТВОЯ ИСТОРИЯ", color = Color(0xFF71829D), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text("Профиль", color = Color(0xFF172B4D), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        }
        item {
            Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Color.Transparent)) {
                Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFFD8EAFF), Color(0xFFCDE3FF)))).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(70.dp).clip(CircleShape).background(Color.White.copy(alpha = .8f)), contentAlignment = Alignment.Center) { Text(ui.avatar, fontSize = 39.sp) }
                        Spacer(Modifier.width(13.dp))
                        Column(Modifier.weight(1f)) {
                            if (editing) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(value = nick, onValueChange = { nick = it.take(20) }, singleLine = true, modifier = Modifier.weight(1f))
                                    TextButton(onClick = { onNick(nick); editing = false }) { Text("OK") }
                                }
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(ui.nick, color = Color(0xFF1B3154), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                                    TextButton(onClick = { editing = true }) { Text("✎") }
                                }
                            }
                            Text("Уровень ${lv.level} · ${lv.title}", color = Color(0xFF7056B3), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        }
                    }
                    LinearProgressIndicator(progress = { (lv.into.toFloat() / lv.need).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(9.dp)), color = Color(0xFF3478F6), trackColor = Color.White.copy(alpha = .65f))
                    Text("${lv.into} / ${lv.need} XP до следующего уровня", color = Color(0xFF647A9A), fontSize = 11.sp)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("🐷", "🐶", "🐱", "🦊", "🐼", "🐸", "🦁", "🐵", "🐰", "🐯").forEach { a ->
                            Box(Modifier.size(40.dp).clip(CircleShape).background(if (a == ui.avatar) Color.White else Color.White.copy(alpha = .45f)).clickable { onAvatar(a) }, contentAlignment = Alignment.Center) { Text(a, fontSize = 21.sp) }
                        }
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ProfileStat("⭐", "Очки", "$points", Modifier.weight(1f), Color(0xFFE5F0FF))
                ProfileStat("🎯", "Задания", "$claimsCount", Modifier.weight(1f), Color(0xFFE5F0FF))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ProfileStat("🔥", "Серия", "$streak дн.", Modifier.weight(1f), Color(0xFFE8F3FF))
                ProfileStat("💰", "Накоплено", rub(saved), Modifier.weight(1f), Color(0xFFE3F6EC))
            }
        }
        item {
            Card(onClick = onCollection, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Row(Modifier.padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(48.dp).background(Color(0xFFE8F3FF), RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) { Text("🎁", fontSize = 25.sp) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Коллекция наград", color = Color(0xFF1B3154), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Собрано $kinds из ${Items.size}", color = Color(0xFF71829D), fontSize = 11.sp)
                    }
                    Text("›", color = Color(0xFF3478F6), fontSize = 27.sp)
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF29223D))) {
                Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("🏆 ТВОЙ РЕЙТИНГ", color = Color(0xFFFFC6DD), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    Text("${ui.avatar} ${ui.nick} · $points XP", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Онлайн-рейтинг друзей появится после подключения облачной синхронизации.", color = Color(0xFFD8D0E5), fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun ProfileStat(emoji: String, title: String, value: String, modifier: Modifier, color: Color) {
    Card(modifier, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = color)) {
        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(emoji, fontSize = 21.sp)
            Text(value, color = Color(0xFF1B3154), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            Text(title, color = Color(0xFF71829D), fontSize = 10.sp)
        }
    }
}

@Composable
fun CollectionScreen(claims: List<Claim>, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val counts = remember(claims) { claims.groupingBy { it.itemId }.eachCount() }
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("←", fontSize = 22.sp) }
            Text("Коллекция наград", fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("${counts.size}/${Items.size}", fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 16.dp))
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(Items) { item -> ItemCard(item, counts[item.id] ?: 0) }
        }
    }
}

@Composable
private fun ItemCard(item: Item, count: Int) {
    val owned = count > 0
    val color = if (owned) Color(item.rarity.color) else Color(0xFF9E9E9E)
    Card(Modifier.fillMaxWidth().border(2.dp, color.copy(alpha = if (owned) 1f else 0.4f), RoundedCornerShape(16.dp))) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(if (owned) item.emoji else "❓", fontSize = 36.sp)
            Text(
                if (owned) item.name else "???", fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center, maxLines = 1
            )
            Text(item.rarity.label, fontSize = 10.sp, color = color)
            if (count > 1) Text("×$count", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun RewardDialog(r: ClaimResult, onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("🎁 Новая награда!", fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
        text = {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(r.item.emoji, fontSize = 72.sp)
                Text(r.item.name, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(r.item.rarity.label, color = Color(r.item.rarity.color), fontWeight = FontWeight.Bold)
                Text("+${r.points} очков")
            }
        },
        confirmButton = { Button(onClick = onClose, modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("Круто!") } }
    )
}

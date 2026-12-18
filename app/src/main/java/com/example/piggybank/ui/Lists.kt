@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.piggybank.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.piggybank.data.Deposit
import com.example.piggybank.data.Goal
import kotlin.math.abs

@Composable
fun HistoryScreen(deposits: List<Deposit>, goals: List<Goal>, onDelete: (Long) -> Unit, showTitle: Boolean = true) {
    val byId = remember(goals) { goals.associateBy { it.id } }
    var toDelete by remember { mutableStateOf<Deposit?>(null) }

    Column(Modifier.fillMaxSize()) {
        if (showTitle) Text("История", fontSize = 28.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
        if (deposits.isEmpty()) {
            Text(
                "Операций пока нет. Пополни копилку, и они появятся здесь.",
                modifier = Modifier.fillMaxWidth().padding(32.dp),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 100.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(deposits, key = { it.id }) { d ->
                val g = byId[d.goalId]
                Card(Modifier.fillMaxWidth().clickable { toDelete = d }) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) { Text(g?.emoji ?: "💰", fontSize = 22.sp) }
                        Column(Modifier.weight(1f)) {
                            Text(g?.title ?: "Удалённая цель", fontWeight = FontWeight.SemiBold)
                            Text(
                                if (d.note.isBlank()) fmtDateTime(d.createdAt) else "${fmtDateTime(d.createdAt)} · ${d.note}",
                                fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            (if (d.amount > 0) "+" else "−") + rub(abs(d.amount)),
                            fontWeight = FontWeight.Bold,
                            color = if (d.amount > 0) Color(0xFF2E7D32) else Color(0xFFC62828)
                        )
                    }
                }
            }
        }
    }

    toDelete?.let { d ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Удалить операцию?") },
            text = { Text("Сумма на цели пересчитается.") },
            confirmButton = { TextButton(onClick = { onDelete(d.id); toDelete = null }) { Text("Удалить") } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Отмена") } }
        )
    }
}

@Composable
fun PopularScreen(onPick: (Template) -> Unit) {
    var cat by remember { mutableStateOf("Все") }
    val list = remember(cat) { if (cat == "Все") Templates else Templates.filter { it.category == cat } }
    Column(Modifier.fillMaxSize().background(Color(0xFFF3F7FF))) {
        Column(Modifier.padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 10.dp)) {
            Text("ВЫБЕРИ СВОЮ МЕЧТУ", color = Color(0xFF71829D), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text("Каталог целей", color = Color(0xFF172B4D), fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(12.dp))
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.Transparent)) {
                Row(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFFE7DEFF), Color(0xFFFFE0EC)))).padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Мечта становится планом", color = Color(0xFF1B3154), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        Text("Выбери цель, задай сумму и копи в своём темпе.", color = Color(0xFF647A9A), fontSize = 11.sp)
                    }
                    Text("✨", fontSize = 34.sp)
                }
            }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Categories.forEach { c ->
                FilterChip(selected = cat == c, onClick = { cat = c }, label = { Text(c) })
            }
        }
        LazyColumn(contentPadding = PaddingValues(start = 18.dp, top = 14.dp, end = 18.dp, bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            items(list) { t ->
                Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Box {
                            CoverArt(t.cover, Modifier.fillMaxWidth().height(154.dp).clip(RoundedCornerShape(18.dp)), 64.sp)
                            Surface(modifier = Modifier.align(Alignment.TopStart).padding(10.dp), shape = RoundedCornerShape(50), color = Color.White.copy(alpha = .9f)) {
                                Text(t.category, Modifier.padding(horizontal = 11.dp, vertical = 6.dp), color = Color(0xFF6950A8), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${t.title} ${t.emoji}", color = Color(0xFF1B3154), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                            Text("🎯", fontSize = 20.sp)
                        }
                        Text(rub(templatePrice(t.price)), color = Color(0xFF7C5DD0), fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                        Button(onClick = { onPick(t) }, modifier = Modifier.fillMaxWidth().height(46.dp), shape = RoundedCornerShape(14.dp)) { Text("＋ Добавить в мои цели") }
                    }
                }
            }
        }
    }
}

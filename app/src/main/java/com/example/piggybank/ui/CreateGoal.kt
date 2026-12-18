@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.piggybank.ui

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import java.time.ZoneId
import java.time.LocalDate
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class Prefill(
    val title: String = "",
    val emoji: String = "🎯",
    val target: Long = 0,
    val cover: Int = 11,
    val category: String = "Другое"
)

@Composable
fun CreateGoalScreen(
    prefill: Prefill,
    onClose: () -> Unit,
    onCreate: (title: String, emoji: String, target: Long, cover: Int, image: Uri?, dueAt: Long?) -> Unit
) {
    val ctx = LocalContext.current
    var title by remember { mutableStateOf(prefill.title) }
    var emoji by remember { mutableStateOf(prefill.emoji) }
    var amount by remember { mutableStateOf(if (prefill.target > 0) prefill.target.toString() else "") }
    var cover by remember { mutableIntStateOf(prefill.cover) }
    var image by remember { mutableStateOf<Uri?>(null) }
    var term by remember { mutableStateOf("") }
    var termUnit by remember { mutableIntStateOf(2) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) image = uri
    }
    val picked = remember(image) {
        image?.let { u ->
            runCatching {
                ctx.contentResolver.openInputStream(u)?.use {
                    BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = 2 })
                }
            }.getOrNull()?.asImageBitmap()
        }
    }
    val target = amount.toLongOrNull() ?: 0L
    val primary = MaterialTheme.colorScheme.primary

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onClose) { Text("←", fontSize = 22.sp) }
            Text("Новая цель", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }

        Box(Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(24.dp))) {
            if (picked != null) {
                Image(bitmap = picked, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            } else {
                CoverArt(cover, Modifier.fillMaxSize(), 80.sp)
            }
        }

        Text("Фото мечты", fontWeight = FontWeight.SemiBold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Box(
                    Modifier
                        .size(78.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .then(if (picked != null) Modifier.border(3.dp, primary, RoundedCornerShape(16.dp)) else Modifier)
                        .clickable {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                    contentAlignment = Alignment.Center
                ) { Text("🖼\nСвоё", fontSize = 14.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center) }
            }
            itemsIndexed(Covers) { i, _ ->
                val selected = picked == null && cover == i
                CoverArt(
                    i,
                    Modifier
                        .size(78.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .then(if (selected) Modifier.border(3.dp, primary, RoundedCornerShape(16.dp)) else Modifier)
                        .clickable { cover = i; image = null; emoji = Covers[i].emoji },
                    32.sp
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = emoji, onValueChange = { emoji = it.take(8) },
                label = { Text("Иконка") }, singleLine = true, modifier = Modifier.width(100.dp)
            )
            OutlinedTextField(
                value = title, onValueChange = { title = it.take(40) },
                label = { Text("На что копим?") }, singleLine = true, modifier = Modifier.weight(1f)
            )
        }
        OutlinedTextField(
            value = amount, onValueChange = { amount = it.filter(Char::isDigit).take(12) },
            label = { Text("Сумма, ${Currency.info.symbol}") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Text("Срок накопления (необязательно)", fontWeight = FontWeight.SemiBold)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = term, onValueChange = { term = it.filter(Char::isDigit).take(3) },
                label = { Text("Сколько") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.width(110.dp)
            )
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("дней", "недель", "месяцев", "лет").forEachIndexed { i, n ->
                    FilterChip(selected = termUnit == i, onClick = { termUnit = i }, label = { Text(n) })
                }
            }
        }
        val termN = term.toLongOrNull() ?: 0L
        val dueDate: LocalDate? = if (termN > 0) {
            when (termUnit) {
                0 -> LocalDate.now().plusDays(termN)
                1 -> LocalDate.now().plusWeeks(termN)
                2 -> LocalDate.now().plusMonths(termN)
                else -> LocalDate.now().plusYears(termN)
            }
        } else null
        val dueAt: Long? = dueDate?.atStartOfDay(ZoneId.systemDefault())?.toInstant()?.toEpochMilli()
        val pace = if (target > 0) paceFor(target, dueAt) else null
        if (pace != null && dueAt != null) {
            Text(
                "К ${fmtDate(dueAt)}: ${rub(pace.perDay)}/день · ${rub(pace.perWeek)}/нед · ${rub(pace.perMonth)}/мес",
                color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold
            )
        } else if (target > 0) {
            Text(
                "Без срока. Укажи срок, и я посчитаю, сколько откладывать в день, неделю и месяц.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Button(
            onClick = { onCreate(title.trim(), emoji.ifBlank { "🎯" }, target, cover, image, dueAt) },
            enabled = title.isNotBlank() && target > 0,
            modifier = Modifier.fillMaxWidth().height(54.dp)
        ) { Text("Создать цель", fontSize = 17.sp) }
    }
}

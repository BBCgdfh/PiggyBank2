@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.piggybank.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.piggybank.Congrats
import com.example.piggybank.data.Goal
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

/** Окно «Пополнить» / «Снять»: дата, время, сумма, заметка, быстрые суммы. */
@Composable
fun MoneySheet(
    goal: Goal,
    total: Long,
    withdraw: Boolean,
    reveal: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (amount: Long, at: Long, note: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(LocalDate.now()) }
    var time by remember { mutableStateOf(LocalTime.now().withSecond(0).withNano(0)) }
    var showDate by remember { mutableStateOf(false) }
    var showTime by remember { mutableStateOf(false) }
    val value = amount.toLongOrNull() ?: 0L
    val valid = value > 0 && (!withdraw || value <= total)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GoalImage(
                    goal, (total.toFloat() / goal.target).coerceIn(0f, 1f), reveal,
                    Modifier.size(56.dp), 28.sp
                )
                Column {
                    Text("${goal.title} ${goal.emoji}", fontSize = 18.sp, fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary)
                    Text("${rub(total)} / ${rub(goal.target)}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { showDate = true }, modifier = Modifier.weight(1f).height(52.dp)) {
                    Text("📅 " + date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")))
                }
                OutlinedButton(onClick = { showTime = true }, modifier = Modifier.weight(1f).height(52.dp)) {
                    Text("🕘 " + time.format(DateTimeFormatter.ofPattern("HH:mm")))
                }
            }
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it.filter(Char::isDigit).take(10) },
                label = { Text(if (withdraw) "Сколько снять, ${Currency.info.symbol}" else "Введите сумму, ${Currency.info.symbol}") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            if (withdraw) Text("Доступно: ${rub(total)}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedTextField(
                value = note, onValueChange = { note = it.take(120) },
                label = { Text("Заметки") }, modifier = Modifier.fillMaxWidth(), minLines = 2
            )
            Text("Быстрая вставка", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(100L, 500L, 1_000L, 5_000L, 10_000L, 50_000L).forEach { v ->
                    AssistChip(onClick = { amount = v.toString() }, label = { Text(rub(v)) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(52.dp)) { Text("Отмена") }
                Button(
                    onClick = {
                        val at = LocalDateTime.of(date, time).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                        onConfirm(value, at, note.trim())
                    },
                    enabled = valid,
                    modifier = Modifier.weight(2f).height(52.dp)
                ) { Text(if (withdraw) "Снять" else "Пополнить") }
            }
        }
    }

    if (showDate) {
        val ds = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(onClick = {
                    ds.selectedDateMillis?.let { date = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate() }
                    showDate = false
                }) { Text("OK") }
            }
        ) { DatePicker(state = ds) }
    }
    if (showTime) {
        val ts = rememberTimePickerState(time.hour, time.minute, true)
        AlertDialog(
            onDismissRequest = { showTime = false },
            confirmButton = {
                TextButton(onClick = { time = LocalTime.of(ts.hour, ts.minute); showTime = false }) { Text("OK") }
            },
            text = { TimeInput(state = ts) }
        )
    }
}

/** Поздравление после пополнения: крутящаяся монета и «ещё N раз». */
@Composable
fun CongratsDialog(c: Congrats, onClose: () -> Unit) {
    val title = remember { listOf("🔥 Деньги в деле!", "🎉 Так держать!", "💪 Ещё один шаг!").random() }
    val transition = rememberInfiniteTransition(label = "coin")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing)),
        label = "angle"
    )
    val message = buildAnnotatedString {
        if (c.completed) {
            append("Цель «${c.goalTitle}» достигнута! Ты молодец 🏆")
        } else {
            append("Вы пополнили копилку на ")
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(rub(c.amount)) }
            append(". Пополните ещё ")
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("${c.timesLeft}") }
            append(" раз с такой же суммой — и мечта станет реальностью 🚀")
        }
    }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(title, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
        text = {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    Modifier
                        .size(110.dp)
                        .graphicsLayer { rotationY = angle; cameraDistance = 12f * density }
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Color(0xFFFFD54F), Color(0xFFFF9800)))),
                    contentAlignment = Alignment.Center
                ) { Text(Currency.info.symbol, fontSize = 56.sp, fontWeight = FontWeight.Bold, color = Color.White) }
                Text("Отлично сработано! 🎉", fontSize = 18.sp)
                if (c.milestone != null && !c.completed) {
                    Text("Уже ${c.milestone}% пути!", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                }
                Text(message, textAlign = TextAlign.Center)
            }
        },
        confirmButton = {
            Button(onClick = onClose, modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("Ok") }
        }
    )
}

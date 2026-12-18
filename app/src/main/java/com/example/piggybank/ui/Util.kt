package com.example.piggybank.ui

import android.graphics.BitmapFactory
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.piggybank.data.Deposit
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** unit: «круглая» сумма для недельного задания в этой валюте (200 ₽ ≈ 5 $). */
class CurrencyInfo(val code: String, val symbol: String, val name: String, val unit: Long)

val Currencies = listOf(
    CurrencyInfo("RUB", "₽", "Российский рубль", 200),
    CurrencyInfo("USD", "$", "Доллар США", 5),
    CurrencyInfo("EUR", "€", "Евро", 5),
    CurrencyInfo("GBP", "£", "Фунт стерлингов", 5),
    CurrencyInfo("UAH", "₴", "Гривна", 200),
    CurrencyInfo("KZT", "₸", "Тенге", 1000),
    CurrencyInfo("BYN", "Br", "Белорусский рубль", 15),
    CurrencyInfo("TRY", "₺", "Турецкая лира", 150),
    CurrencyInfo("CNY", "¥", "Юань", 30),
    CurrencyInfo("PLN", "zł", "Злотый", 20),
    CurrencyInfo("GEL", "₾", "Лари", 15),
    CurrencyInfo("AMD", "֏", "Драм", 2000)
)

/** Выбранная валюта. Это состояние Compose, поэтому все тексты с суммами обновляются сами. */
object Currency {
    var index by mutableIntStateOf(0)
    val info: CurrencyInfo get() = Currencies[index.coerceIn(0, Currencies.lastIndex)]
}

fun rub(v: Long): String =
    NumberFormat.getIntegerInstance(Locale("ru")).format(v) + " " + Currency.info.symbol

/** Цены готовых целей заданы в рублях, для других валют пересчитываем примерно. */
fun templatePrice(p: Long): Long {
    val f = Currency.info.unit / 200.0
    if (f == 1.0) return p
    val v = p * f
    val digits = v.toLong().toString().length
    val step = Math.pow(10.0, (digits - 2).coerceAtLeast(0).toDouble())
    return (Math.round(v / step) * step).toLong().coerceAtLeast(1L)
}

fun dateOf(ms: Long): LocalDate = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).toLocalDate()

fun fmtDate(ms: Long): String =
    Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))

fun fmtDateTime(ms: Long): String =
    Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))

/** Серия: сколько дней подряд были пополнения (серия жива, пока не кончился сегодняшний день). */
fun streakOf(deposits: List<Deposit>): Int {
    val days = deposits.filter { it.amount > 0 }.map { dateOf(it.createdAt) }.toSet()
    var d = LocalDate.now()
    if (d !in days) d = d.minusDays(1)
    var count = 0
    while (d in days) {
        count++
        d = d.minusDays(1)
    }
    return count
}

fun decodeSampled(path: String): ImageBitmap? =
    BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = 2 })?.asImageBitmap()

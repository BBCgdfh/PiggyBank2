package com.example.piggybank.data

import kotlin.random.Random

enum class Rarity(val label: String, val color: Long) {
    COMMON("Обычная", 0xFF9E9E9E),
    RARE("Редкая", 0xFF2196F3),
    EPIC("Эпическая", 0xFF9C27B0),
    LEGENDARY("Легендарная", 0xFFFFB300)
}

class Item(val id: Int, val emoji: String, val name: String, val rarity: Rarity)

class ClaimResult(val item: Item, val points: Int)

val Items = listOf(
    Item(1, "🍎", "Яблочко", Rarity.COMMON),
    Item(2, "🥕", "Морковка", Rarity.COMMON),
    Item(3, "⚽", "Мячик", Rarity.COMMON),
    Item(4, "🎈", "Шарик", Rarity.COMMON),
    Item(5, "🧦", "Носочек", Rarity.COMMON),
    Item(6, "🍪", "Печенька", Rarity.COMMON),
    Item(7, "🌻", "Подсолнух", Rarity.COMMON),
    Item(8, "🍀", "Клевер", Rarity.COMMON),
    Item(9, "🎀", "Бантик", Rarity.COMMON),
    Item(10, "🧸", "Мишка", Rarity.COMMON),
    Item(11, "🎩", "Цилиндр", Rarity.RARE),
    Item(12, "🕶️", "Очки", Rarity.RARE),
    Item(13, "🎸", "Гитара", Rarity.RARE),
    Item(14, "🚀", "Ракета", Rarity.RARE),
    Item(15, "🌈", "Радуга", Rarity.RARE),
    Item(16, "🦄", "Единорог", Rarity.RARE),
    Item(17, "🏅", "Медаль", Rarity.RARE),
    Item(18, "🐉", "Дракон", Rarity.EPIC),
    Item(19, "💎", "Алмаз", Rarity.EPIC),
    Item(20, "🔮", "Шар судьбы", Rarity.EPIC),
    Item(21, "🛸", "НЛО", Rarity.EPIC),
    Item(22, "👑", "Золотая корона", Rarity.LEGENDARY),
    Item(23, "🏆", "Кубок чемпиона", Rarity.LEGENDARY),
    Item(24, "🌟", "Звезда мечты", Rarity.LEGENDARY)
)

/** tier: 0 = ежедневное задание, 1 = недельное, 2 = месячное. Чем выше tier, тем реже выпадают обычные. */
fun rollItem(tier: Int, owned: Set<Int>): Item {
    val weights = when (tier) {
        0 -> listOf(88, 11, 1, 0)
        1 -> listOf(45, 40, 14, 1)
        else -> listOf(0, 40, 45, 15)
    }
    var r = Random.nextInt(100)
    var idx = 0
    for ((i, w) in weights.withIndex()) {
        if (r < w) {
            idx = i
            break
        }
        r -= w
    }
    val rarity = Rarity.entries[idx]
    val pool = Items.filter { it.rarity == rarity }
    val fresh = pool.filter { it.id !in owned }
    return (if (fresh.isNotEmpty() && Random.nextInt(100) < 70) fresh else pool).random()
}

class LevelInfo(val level: Int, val into: Int, val need: Int, val title: String)

private val LevelTitles = listOf(
    "Новичок", "Копейка", "Бережливый", "Экономист", "Финансист", "Мастер накоплений", "Легенда копилки"
)

fun levelInfo(points: Int): LevelInfo {
    var level = 1
    while (points >= 40 * level * level) level++
    val base = 40 * (level - 1) * (level - 1)
    val next = 40 * level * level
    return LevelInfo(level, points - base, next - base, LevelTitles[minOf(level - 1, LevelTitles.lastIndex)])
}

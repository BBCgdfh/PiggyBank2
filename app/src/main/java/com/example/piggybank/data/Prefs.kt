package com.example.piggybank.data

import android.content.Context
import java.util.UUID

enum class Tone(val label: String) {
    MOTIVATING("Мотивирующий"),
    FUNNY("Шутливый"),
    STRICT("Строгий")
}

data class ReminderSettings(
    val enabled: Boolean,
    val hour: Int,
    val minute: Int,
    val tone: Tone
)

/** theme: 0 = как в системе, 1 = светлая, 2 = тёмная; currency: индекс в списке валют. */
data class UiSettings(
    val theme: Int,
    val reveal: Boolean,
    val currency: Int,
    val mascot: Boolean,
    val nick: String,
    val avatar: String
)

object Prefs {
    private fun p(c: Context) = c.getSharedPreferences("piggy_prefs", Context.MODE_PRIVATE)

    fun load(c: Context): ReminderSettings {
        val s = p(c)
        return ReminderSettings(
            enabled = s.getBoolean("enabled", false),
            hour = s.getInt("hour", 20),
            minute = s.getInt("minute", 0),
            tone = Tone.entries.getOrElse(s.getInt("tone", 0)) { Tone.MOTIVATING }
        )
    }

    fun save(c: Context, r: ReminderSettings) {
        p(c).edit()
            .putBoolean("enabled", r.enabled)
            .putInt("hour", r.hour)
            .putInt("minute", r.minute)
            .putInt("tone", r.tone.ordinal)
            .apply()
    }

    fun loadUi(c: Context): UiSettings {
        val s = p(c)
        val nick = s.getString("nick", null)
            ?: "Копилка${(1000..9999).random()}".also { s.edit().putString("nick", it).apply() }
        return UiSettings(
            theme = s.getInt("theme", 0),
            reveal = s.getBoolean("reveal", true),
            currency = s.getInt("currency", 0),
            mascot = s.getBoolean("mascot", true),
            nick = nick,
            avatar = s.getString("avatar", "🐷") ?: "🐷"
        )
    }

    fun gameCoins(c: Context): Int = p(c).getInt("game_coins", 30)
    fun saveGameCoins(c: Context, value: Int) { p(c).edit().putInt("game_coins", value.coerceAtLeast(0)).apply() }
    fun petFeedCount(c: Context): Int = p(c).getInt("pet_feed_count", 0)
    fun savePetFeedCount(c: Context, value: Int) { p(c).edit().putInt("pet_feed_count", value.coerceAtLeast(0)).apply() }
    fun ownedPetItems(c: Context): Set<String> = p(c).getStringSet("pet_items", setOf("basic"))?.toSet() ?: setOf("basic")
    fun saveOwnedPetItems(c: Context, value: Set<String>) { p(c).edit().putStringSet("pet_items", value.toSet()).apply() }

    fun saveUi(c: Context, u: UiSettings) {
        p(c).edit()
            .putInt("theme", u.theme)
            .putBoolean("reveal", u.reveal)
            .putInt("currency", u.currency)
            .putBoolean("mascot", u.mascot)
            .putString("nick", u.nick)
            .putString("avatar", u.avatar)
            .apply()
    }

    /** Постоянный анонимный id пользователя, понадобится для онлайн-части. */
    fun userId(c: Context): String {
        val s = p(c)
        return s.getString("uid", null) ?: UUID.randomUUID().toString().also { s.edit().putString("uid", it).apply() }
    }
}

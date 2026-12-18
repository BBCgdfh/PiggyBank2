package com.example.piggybank

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.piggybank.data.*
import com.example.piggybank.online.*
import com.example.piggybank.ui.Currency
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class Congrats(
    val goalTitle: String,
    val amount: Long,
    val timesLeft: Long,
    val milestone: Int?,
    val completed: Boolean
)

class PiggyViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = PiggyDb.get(app).dao()
    private val dayMs = 86_400_000L

    val goals: StateFlow<List<Goal>> =
        dao.goals().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val deposits: StateFlow<List<Deposit>> =
        dao.deposits().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val rules: StateFlow<List<AutoRule>> =
        dao.rules().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val habits: StateFlow<List<Habit>> =
        dao.habits().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val claims: StateFlow<List<Claim>> =
        dao.claims().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val totals: StateFlow<Map<Long, Long>> = deposits
        .map { list -> list.groupBy { it.goalId }.mapValues { (_, v) -> v.sumOf { it.amount } } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    val points: StateFlow<Int> = claims
        .map { list -> list.sumOf { it.points } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val ui = MutableStateFlow(Prefs.loadUi(app))
    val gameCoins = MutableStateFlow(Prefs.gameCoins(app))
    val petFeedCount = MutableStateFlow(Prefs.petFeedCount(app))
    val ownedPetItems = MutableStateFlow(Prefs.ownedPetItems(app))

    private fun changeCoins(delta: Int) {
        val next = (gameCoins.value + delta).coerceAtLeast(0)
        gameCoins.value = next
        Prefs.saveGameCoins(getApplication(), next)
    }

    fun feedPet() {
        if (gameCoins.value < 10) return
        changeCoins(-10)
        petFeedCount.value += 1
        Prefs.savePetFeedCount(getApplication(), petFeedCount.value)
    }

    fun buyPetItem(id: String, price: Int) {
        if (id in ownedPetItems.value || gameCoins.value < price) return
        changeCoins(-price)
        val next = ownedPetItems.value + id
        ownedPetItems.value = next
        Prefs.saveOwnedPetItems(getApplication(), next)
    }

    private val _events = MutableSharedFlow<Congrats>(extraBufferCapacity = 4)
    val events: SharedFlow<Congrats> = _events

    private val _rewards = MutableSharedFlow<ClaimResult>(extraBufferCapacity = 4)
    val rewards: SharedFlow<ClaimResult> = _rewards

    // ---------- онлайн ----------
    private val repo = OnlineRepo(app)
    val online = MutableStateFlow(OnlineUi())
    val detail = MutableStateFlow<GoalDetail?>(null)
    private var currentGoal: String? = null

    init {
        Currency.index = ui.value.currency
        viewModelScope.launch { processRules() }
        viewModelScope.launch {
            delay(1500)
            refreshOnline()
        }
    }

    // ---------- настройки и профиль ----------
    private fun updateUi(u: UiSettings) {
        ui.value = u
        Prefs.saveUi(getApplication(), u)
    }

    fun setTheme(t: Int) = updateUi(ui.value.copy(theme = t))
    fun setReveal(r: Boolean) = updateUi(ui.value.copy(reveal = r))
    fun setMascot(m: Boolean) = updateUi(ui.value.copy(mascot = m))
    fun setAvatar(a: String) = updateUi(ui.value.copy(avatar = a))

    fun setNick(n: String) {
        val clean = n.trim().take(20)
        if (clean.isNotBlank()) updateUi(ui.value.copy(nick = clean))
    }

    fun setCurrency(i: Int) {
        Currency.index = i
        updateUi(ui.value.copy(currency = i))
    }

    // ---------- цели ----------
    fun createGoal(title: String, emoji: String, target: Long, cover: Int, category: String, imageUri: Uri?, dueAt: Long? = null) {
        viewModelScope.launch {
            val path = imageUri?.let { withContext(Dispatchers.IO) { copyImage(it) } }
            dao.insertGoal(
                Goal(
                    title = title, emoji = emoji, target = target, imagePath = path,
                    coverIndex = cover, category = category, createdAt = System.currentTimeMillis(), dueAt = dueAt
                )
            )
        }
    }

    fun deleteGoal(goal: Goal) {
        viewModelScope.launch {
            dao.deleteDepositsOf(goal.id)
            dao.deleteRulesOf(goal.id)
            dao.deleteGoal(goal.id)
        }
    }

    // ---------- деньги ----------
    fun deposit(goal: Goal, amount: Long, at: Long, note: String) {
        if (amount <= 0) return
        viewModelScope.launch {
            val before = totals.value[goal.id] ?: 0L
            val after = before + amount
            dao.insertDeposit(Deposit(goalId = goal.id, amount = amount, createdAt = at, note = note))
            changeCoins((amount / 100L).toInt().coerceIn(1, 25))
            val milestone = listOf(100, 75, 50, 25).firstOrNull {
                before * 100 < it * goal.target && after * 100 >= it * goal.target
            }
            val left = goal.target - after
            val times = if (left <= 0) 0L else (left + amount - 1) / amount
            _events.emit(Congrats(goal.title, amount, times, milestone, after >= goal.target))
        }
    }

    fun withdraw(goal: Goal, amount: Long, at: Long, note: String) {
        val have = totals.value[goal.id] ?: 0L
        val a = minOf(amount, have)
        if (a <= 0) return
        viewModelScope.launch {
            dao.insertDeposit(Deposit(goalId = goal.id, amount = -a, createdAt = at, note = note))
        }
    }

    fun deleteDeposit(id: Long) {
        viewModelScope.launch { dao.deleteDeposit(id) }
    }

    // ---------- задания и награды ----------
    fun claim(key: String, points: Int, tier: Int) {
        viewModelScope.launch {
            if (claims.value.any { it.claimKey == key }) return@launch
            val owned = claims.value.map { it.itemId }.toSet()
            val item = rollItem(tier, owned)
            dao.insertClaim(Claim(key, points, System.currentTimeMillis(), item.id))
            changeCoins(10 + tier * 5)
            _rewards.emit(ClaimResult(item, points))
        }
    }

    // ---------- автопополнение ----------
    fun addRule(goalId: Long, amount: Long, periodDays: Int) {
        viewModelScope.launch {
            dao.insertRule(
                AutoRule(
                    goalId = goalId, amount = amount, periodDays = periodDays,
                    nextAt = System.currentTimeMillis() + periodDays * dayMs
                )
            )
        }
    }

    fun deleteRule(id: Long) {
        viewModelScope.launch { dao.deleteRule(id) }
    }

    private suspend fun processRules() {
        val now = System.currentTimeMillis()
        for (r in dao.rulesNow()) {
            var next = r.nextAt
            var guard = 0
            var changed = false
            while (next <= now && guard++ < 400) {
                dao.insertDeposit(
                    Deposit(goalId = r.goalId, amount = r.amount, createdAt = next, note = "Автопополнение")
                )
                next += r.periodDays * dayMs
                changed = true
            }
            if (changed) dao.updateRule(r.copy(nextAt = next))
        }
    }

    // ---------- вредные привычки ----------
    fun addHabit(name: String, costPerDay: Long) {
        viewModelScope.launch {
            dao.insertHabit(Habit(name = name, costPerDay = costPerDay, startedAt = System.currentTimeMillis()))
        }
    }

    fun deleteHabit(id: Long) {
        viewModelScope.launch { dao.deleteHabit(id) }
    }

    // ---------- онлайн: друзья, общие цели, чат ----------
    private fun errText(e: Exception): String = when (e) {
        is ApiException -> e.message ?: "Ошибка сервера"
        is java.io.IOException -> "Нет соединения с сервером"
        else -> e.message ?: "Ошибка"
    }

    private fun launchOnline(notice: String? = null, block: suspend () -> Unit) {
        viewModelScope.launch {
            online.update { it.copy(loading = true) }
            try {
                block()
                online.update { it.copy(error = null, notice = notice ?: it.notice) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                online.update { it.copy(error = errText(e), notice = null) }
            }
            online.update { it.copy(loading = false) }
        }
    }

    private suspend fun loadAll() {
        val s = ui.value
        val tot = totals.value
        val done = goals.value.count { (tot[it.id] ?: 0L) >= it.target }
        val kinds = claims.value.map { it.itemId }.toSet().size
        val code = repo.syncProfile(s.nick, s.avatar, points.value, done, kinds)
        val board = repo.board()
        val shared = repo.sharedGoals()
        online.update {
            it.copy(connected = true, code = code, myId = repo.session.userId, board = board, goals = shared)
        }
    }

    fun refreshOnline() = launchOnline { loadAll() }

    /** Тихо отправляет очки и достижения на сервер, если мы уже подключены. */
    fun syncStats() {
        if (!online.value.connected) return
        viewModelScope.launch {
            try {
                val s = ui.value
                val tot = totals.value
                val done = goals.value.count { (tot[it.id] ?: 0L) >= it.target }
                repo.syncProfile(s.nick, s.avatar, points.value, done, claims.value.map { it.itemId }.toSet().size)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
            }
        }
    }

    fun addFriend(code: String) = launchOnline("Друг добавлен 🎉") {
        repo.addFriend(code)
        loadAll()
    }

    fun createShared(title: String, emoji: String, target: Long, cover: Int) =
        launchOnline("Общая цель создана 🎉") {
            repo.createShared(title, emoji, target, cover)
            loadAll()
        }

    fun shareGoal(goal: Goal) = createShared(goal.title, goal.emoji, goal.target, goal.coverIndex)

    fun clearNotice() {
        online.update { it.copy(notice = null) }
    }

    fun openGoal(id: String) {
        currentGoal = id
        detail.value = null
        refreshDetail()
    }

    fun closeGoal() {
        currentGoal = null
        detail.value = null
    }

    private fun launchDetail(block: suspend (String) -> Unit) {
        val id = currentGoal ?: return
        viewModelScope.launch {
            try {
                block(id)
                if (currentGoal == id) detail.value = repo.detail(id)
                online.update { it.copy(error = null) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                online.update { it.copy(error = errText(e)) }
            }
        }
    }

    fun refreshDetail() = launchDetail { }

    fun toggleReaction(depositId: String, mine: Boolean) = launchDetail { id -> repo.setReaction(id, depositId, !mine) }

    fun sendMessage(text: String) = launchDetail { id -> repo.sendMessage(id, text.trim()) }

    fun addSharedDeposit(amount: Long, note: String) = launchDetail { id -> repo.addDeposit(id, amount, note) }

    fun invite(friendId: String) = launchDetail { id ->
        repo.invite(id, friendId)
        online.update { it.copy(notice = "Друг приглашён в цель 🎉") }
    }

    private fun copyImage(uri: Uri): String? {
        val ctx = getApplication<Application>()
        val file = File(ctx.filesDir, "goal_${System.currentTimeMillis()}.jpg")
        ctx.contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { input.copyTo(it) }
        } ?: return null
        return file.absolutePath
    }
}

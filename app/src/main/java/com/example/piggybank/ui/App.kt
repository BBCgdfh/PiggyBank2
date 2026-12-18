@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.piggybank.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.piggybank.Congrats
import com.example.piggybank.PiggyViewModel
import com.example.piggybank.data.ClaimResult
import com.example.piggybank.data.Goal
import com.example.piggybank.data.UiSettings

@Composable
fun PiggyApp(vm: PiggyViewModel) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    val dark = when (ui.theme) {
        1 -> false
        2 -> true
        else -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (dark) darkColorScheme(
            primary = Color(0xFF75B9FF), secondary = Color(0xFF9CCBFF),
            background = Color(0xFF101D32), surface = Color(0xFF172A46),
            surfaceVariant = Color(0xFF243B5C)
        )
        else lightColorScheme(
            primary = Color(0xFF3478F6),
            onPrimary = Color.White,
            secondary = Color(0xFF3478F6),
            background = Color(0xFFF3F7FF),
            surface = Color.White,
            surfaceVariant = Color(0xFFE5F0FF),
            primaryContainer = Color(0xFFDCEBFF),
            onPrimaryContainer = Color(0xFF173B70)
        )
    ) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Root(vm, ui)
        }
    }
}

@Composable
private fun Root(vm: PiggyViewModel, ui: UiSettings) {
    val goals by vm.goals.collectAsStateWithLifecycle()
    val totals by vm.totals.collectAsStateWithLifecycle()
    val deposits by vm.deposits.collectAsStateWithLifecycle()
    val rules by vm.rules.collectAsStateWithLifecycle()
    val habits by vm.habits.collectAsStateWithLifecycle()
    val claims by vm.claims.collectAsStateWithLifecycle()
    val points by vm.points.collectAsStateWithLifecycle()
    val gameCoins by vm.gameCoins.collectAsStateWithLifecycle()
    val petFeedCount by vm.petFeedCount.collectAsStateWithLifecycle()
    val ownedPetItems by vm.ownedPetItems.collectAsStateWithLifecycle()
    val online by vm.online.collectAsStateWithLifecycle()
    val detail by vm.detail.collectAsStateWithLifecycle()

    var tab by rememberSaveable { mutableIntStateOf(0) }
    var creating by remember { mutableStateOf<Prefill?>(null) }
    var depositFor by remember { mutableStateOf<Goal?>(null) }
    var withdrawFor by remember { mutableStateOf<Goal?>(null) }
    var congrats by remember { mutableStateOf<Congrats?>(null) }
    var reward by remember { mutableStateOf<ClaimResult?>(null) }
    var showCollection by remember { mutableStateOf(false) }
    var showPet by remember { mutableStateOf(false) }
    var showPopular by remember { mutableStateOf(false) }
    var sharedOpen by remember { mutableStateOf<String?>(null) }
    var confetti by remember { mutableIntStateOf(0) }
    val mascot = remember { MascotState() }

    val claimKeys = remember(claims) { claims.map { it.claimKey }.toSet() }
    val leader = online.board.size >= 2 && online.board.firstOrNull()?.isMe == true
    val quests = remember(deposits, claimKeys, ui.currency, leader) {
        buildQuests(deposits, claimKeys, Currency.info.unit, leader)
    }
    val ownedKinds = remember(claims) { claims.map { it.itemId }.toSet().size }

    LaunchedEffect(Unit) {
        vm.events.collect {
            congrats = it
            mascot.touch()
            mascot.cheer(
                when {
                    it.completed -> "Мы сделали это! 🏆"
                    it.milestone != null -> "Уже ${it.milestone}%! Так держать!"
                    else -> listOf("Ура! Монетки!", "Ням, вкусные деньги!", "Мы ближе к мечте!").random()
                }
            )
        }
    }
    LaunchedEffect(Unit) {
        vm.rewards.collect {
            reward = it
            mascot.touch()
            mascot.cheer("Ого, новая награда! ${it.item.emoji}")
        }
    }
    LaunchedEffect(tab) {
        mascot.touch()
        if (tab == 3) vm.refreshOnline()
    }
    LaunchedEffect(points, ui.nick, ui.avatar) { vm.syncStats() }

    val c = creating
    val sid = sharedOpen
    Box(Modifier.fillMaxSize()) {
        if (showPet) {
            PetScreen(
                coins = gameCoins, feedCount = petFeedCount, owned = ownedPetItems,
                onFeed = { vm.feedPet(); mascot.cheer("Ням-ням! Спасибо за яблочко! 🍎") },
                onBuy = { id, price -> vm.buyPetItem(id, price) },
                onBack = { showPet = false }
            )
        } else if (c != null) {
            BackHandler { creating = null }
            CreateGoalScreen(c, onClose = { creating = null }) { title, emoji, target, cover, uri, due ->
                vm.createGoal(title, emoji, target, cover, c.category, uri, due)
                creating = null
                tab = 0
            }
        } else if (showCollection) {
            CollectionScreen(claims) { showCollection = false }
        } else if (showPopular) {
            BackHandler { showPopular = false }
            Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
                TextButton(onClick = { showPopular = false }) { Text("← Назад") }
                Box(Modifier.weight(1f)) {
                    PopularScreen { t ->
                        creating = Prefill(t.title, t.emoji, templatePrice(t.price), t.cover, t.category)
                        showPopular = false
                    }
                }
            }
        } else if (sid != null) {
            val sg = online.goals.firstOrNull { it.id == sid }
            if (sg != null) {
                SharedGoalScreen(
                    goal = sg, detail = detail, myId = online.myId, friends = online.board,
                    onBack = { vm.closeGoal(); sharedOpen = null; vm.refreshOnline() },
                    onPoll = { vm.refreshDetail() },
                    onDeposit = { amount, note -> vm.addSharedDeposit(amount, note) },
                    onSend = { vm.sendMessage(it) },
                    onInvite = { vm.invite(it) },
                    onReact = { depId, mine -> vm.toggleReaction(depId, mine) }
                )
            } else {
                LaunchedEffect(Unit) { sharedOpen = null }
            }
        } else {
            Scaffold(
                bottomBar = {
                    NavigationBar(containerColor = Color.White, contentColor = Color(0xFF3478F6)) {
                        listOf(
                            "🏠" to "Главная",
                            "🎯" to "Задания",
                            "👤" to "Профиль",
                            "👥" to "Друзья",
                            "⋯" to "Больше"
                        ).forEachIndexed { i, (e, n) ->
                            NavigationBarItem(
                                selected = tab == i,
                                onClick = { tab = i },
                                icon = { Text(e, fontSize = 20.sp) },
                                label = { Text(n, fontSize = 10.sp, maxLines = 1) }
                            )
                        }
                    }
                },
                floatingActionButton = {
                    if (tab == 0) FloatingActionButton(onClick = { creating = Prefill() }) { Text("＋", fontSize = 26.sp) }
                }
            ) { pad ->
                Box(Modifier.padding(pad)) {
                    when (tab) {
                        0 -> HomeScreen(
                            goals = goals, totals = totals, deposits = deposits, reveal = ui.reveal,
                            onDeposit = { depositFor = it },
                            onWithdraw = { withdrawFor = it },
                            onDelete = { vm.deleteGoal(it) },
                            onAdd = { creating = Prefill() },
                            coins = gameCoins, points = points,
                            onOpenPet = { showPet = true }, onOpenQuests = { tab = 1 },
                            onShare = { vm.shareGoal(it); tab = 3 },
                            onPopular = { showPopular = true }
                        )
                        1 -> QuestsScreen(
                            quests = quests, points = points, owned = ownedKinds,
                            onClaim = { vm.claim(it.key, it.points, it.period.tier) },
                            onCollection = { showCollection = true }
                        )
                        2 -> ProfileScreen(
                            ui = ui, points = points, claimsCount = claims.size, kinds = ownedKinds,
                            streak = streakOf(deposits), saved = deposits.sumOf { it.amount },
                            onNick = { vm.setNick(it) }, onAvatar = { vm.setAvatar(it) },
                            onCollection = { showCollection = true }
                        )
                        3 -> FriendsScreen(
                            state = online,
                            onRefresh = { vm.refreshOnline() },
                            onAddFriend = { vm.addFriend(it) },
                            onCreateShared = { t, e, amt, cov -> vm.createShared(t, e, amt, cov) },
                            onOpenGoal = { vm.openGoal(it.id); sharedOpen = it.id },
                            onDismissNotice = { vm.clearNotice() }
                        )
                        else -> MoreScreen(vm, goals, totals, deposits, rules, habits, ui, onOpenPopular = { showPopular = true })
                    }
                    if (ui.mascot && tab != 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 8.dp, bottom = 8.dp)
                                .size(104.dp)
                                .clickable { goals.firstOrNull()?.let { depositFor = it } }
                        ) {
                            PiggyCharacter(Modifier.fillMaxSize())
                        }
                    }
                }
            }
        }
        ConfettiOverlay(trigger = confetti)
    }

    depositFor?.let { g ->
        MoneySheet(g, totals[g.id] ?: 0L, false, ui.reveal, onDismiss = { depositFor = null }) { amount, at, note ->
            vm.deposit(g, amount, at, note)
            depositFor = null
        }
    }
    withdrawFor?.let { g ->
        MoneySheet(g, totals[g.id] ?: 0L, true, ui.reveal, onDismiss = { withdrawFor = null }) { amount, at, note ->
            vm.withdraw(g, amount, at, note)
            withdrawFor = null
        }
    }
    congrats?.let { cg ->
        CongratsDialog(cg) {
            if (cg.milestone != null) confetti++
            congrats = null
        }
    }
    reward?.let { r ->
        RewardDialog(r) {
            confetti++
            reward = null
        }
    }
}

package com.example.piggybank.online

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.OffsetDateTime

object Config {
    const val URL = "https://mvwqtpehtmmvrlzwnbsa.supabase.co"
    const val KEY = "sb_publishable_P3P-l5DwUUHu8QEtOIBuow_KSwbD8YW"
}

class ApiException(message: String) : Exception(message)

data class BoardRow(
    val id: String, val nick: String, val avatar: String,
    val points: Int, val goalsDone: Int, val rewards: Int, val isMe: Boolean
)

data class SharedGoal(
    val id: String, val title: String, val emoji: String,
    val target: Long, val cover: Int, val total: Long, val members: Int
)

data class SDeposit(val id: String, val userId: String, val amount: Long, val note: String, val at: Long)
data class Msg(val id: Long, val userId: String, val body: String, val at: Long)
data class Member(val id: String, val nick: String, val avatar: String)
data class GoalDetail(
    val goalId: String,
    val deposits: List<SDeposit>,
    val messages: List<Msg>,
    val members: Map<String, Member>,
    val reactions: Map<String, List<String>> = emptyMap()
)

data class OnlineUi(
    val connected: Boolean = false,
    val loading: Boolean = false,
    val error: String? = null,
    val notice: String? = null,
    val code: String = "",
    val myId: String = "",
    val board: List<BoardRow> = emptyList(),
    val goals: List<SharedGoal> = emptyList()
)

private fun httpCall(method: String, url: String, headers: Map<String, String>, body: String?): Pair<Int, String> {
    val c = URL(url).openConnection() as HttpURLConnection
    try {
        c.requestMethod = method
        c.connectTimeout = 15_000
        c.readTimeout = 20_000
        headers.forEach { (k, v) -> c.setRequestProperty(k, v) }
        if (body != null) {
            c.doOutput = true
            c.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
        }
        val code = c.responseCode
        val stream = if (code in 200..299) c.inputStream else c.errorStream
        val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
        return code to text
    } finally {
        c.disconnect()
    }
}

private fun errorText(text: String, code: Int): String {
    if (text.contains("anonymous_provider_disabled")) {
        return "В Supabase выключен анонимный вход: Authentication → Sign In / Providers → Allow anonymous sign-ins"
    }
    return try {
        val o = JSONObject(text)
        listOf("message", "msg", "error_description", "error")
            .map { o.optString(it, "") }
            .firstOrNull { it.isNotBlank() } ?: "Ошибка сервера ($code)"
    } catch (e: Exception) {
        "Ошибка сервера ($code)"
    }
}

class Session(context: Context) {
    private val prefs = context.getSharedPreferences("piggy_session", Context.MODE_PRIVATE)
    private val lock = Mutex()

    val userId: String get() = prefs.getString("uid", "") ?: ""

    fun invalidate() {
        prefs.edit().putLong("exp", 0L).apply()
    }

    suspend fun token(): String = lock.withLock {
        val access = prefs.getString("access", "") ?: ""
        val exp = prefs.getLong("exp", 0L)
        val now = System.currentTimeMillis() / 1000
        if (access.isNotEmpty() && now < exp - 60) return@withLock access
        val refresh = prefs.getString("refresh", "") ?: ""
        if (refresh.isNotEmpty()) {
            val r = authCall("/auth/v1/token?grant_type=refresh_token", JSONObject().put("refresh_token", refresh), true)
            if (r != null) return@withLock save(r)
        }
        val r = authCall("/auth/v1/signup", JSONObject().put("data", JSONObject()), false)
            ?: throw ApiException("Не удалось войти на сервер")
        save(r)
    }

    private suspend fun authCall(path: String, body: JSONObject, soft: Boolean): JSONObject? =
        withContext(Dispatchers.IO) {
            val (code, text) = httpCall(
                "POST", Config.URL + path,
                mapOf("apikey" to Config.KEY, "Content-Type" to "application/json"),
                body.toString()
            )
            if (code in 200..299) JSONObject(text)
            else if (soft) null
            else throw ApiException(errorText(text, code))
        }

    private fun save(j: JSONObject): String {
        val access = j.getString("access_token")
        val expiresAt = if (j.has("expires_at")) j.getLong("expires_at")
        else System.currentTimeMillis() / 1000 + j.optLong("expires_in", 3600L)
        prefs.edit()
            .putString("access", access)
            .putString("refresh", j.optString("refresh_token", ""))
            .putLong("exp", expiresAt)
            .putString("uid", j.getJSONObject("user").getString("id"))
            .apply()
        return access
    }
}

class OnlineRepo(context: Context) {
    val session = Session(context)

    private suspend fun rest(method: String, path: String, body: String? = null, prefer: String? = null): String {
        var lastError = "Ошибка сервера"
        for (attempt in 0..1) {
            val token = session.token()
            val result = withContext(Dispatchers.IO) {
                val h = mutableMapOf(
                    "apikey" to Config.KEY,
                    "Authorization" to "Bearer $token",
                    "Content-Type" to "application/json"
                )
                if (prefer != null) h["Prefer"] = prefer
                httpCall(method, Config.URL + "/rest/v1" + path, h, body)
            }
            val (code, text) = result
            if (code in 200..299) return text
            if (code == 401 && attempt == 0) {
                session.invalidate()
                continue
            }
            lastError = errorText(text, code)
            break
        }
        throw ApiException(lastError)
    }

    private suspend fun rpc(fn: String, args: JSONObject): String = rest("POST", "/rpc/$fn", args.toString())

    private fun ms(s: String): Long = try {
        OffsetDateTime.parse(s).toInstant().toEpochMilli()
    } catch (e: Exception) {
        0L
    }

    suspend fun syncProfile(nick: String, avatar: String, points: Int, done: Int, rewards: Int): String {
        val t = rpc(
            "sync_profile",
            JSONObject().put("p_nick", nick).put("p_avatar", avatar)
                .put("p_points", points).put("p_done", done).put("p_rewards", rewards)
        )
        return JSONObject(t).getString("code")
    }

    suspend fun addFriend(code: String) {
        rpc("add_friend", JSONObject().put("p_code", code.trim()))
    }

    suspend fun board(): List<BoardRow> {
        val a = JSONArray(rpc("friends_board", JSONObject()))
        return (0 until a.length()).map {
            val o = a.getJSONObject(it)
            BoardRow(
                o.getString("id"), o.getString("nick"), o.getString("avatar"),
                o.getInt("points"), o.getInt("goals_done"), o.getInt("rewards"), o.getBoolean("is_me")
            )
        }
    }

    suspend fun sharedGoals(): List<SharedGoal> {
        val a = JSONArray(rpc("my_shared_goals", JSONObject()))
        return (0 until a.length()).map {
            val o = a.getJSONObject(it)
            SharedGoal(
                o.getString("id"), o.getString("title"), o.getString("emoji"),
                o.getLong("target"), o.getInt("cover"), o.getLong("total"), o.getInt("members")
            )
        }
    }

    suspend fun createShared(title: String, emoji: String, target: Long, cover: Int): String {
        val t = rpc(
            "create_shared_goal",
            JSONObject().put("p_title", title).put("p_emoji", emoji).put("p_target", target).put("p_cover", cover)
        )
        return t.trim().trim('"')
    }

    suspend fun invite(goalId: String, friendId: String) {
        rpc("invite_friend", JSONObject().put("p_goal", goalId).put("p_friend", friendId))
    }

    suspend fun detail(goalId: String): GoalDetail {
        val deps = JSONArray(
            rest("GET", "/shared_deposits?goal_id=eq.$goalId&select=id,user_id,amount,note,created_at&order=created_at.asc&limit=500")
        )
        val msgs = JSONArray(
            rest("GET", "/messages?goal_id=eq.$goalId&select=id,user_id,body,created_at&order=id.desc&limit=100")
        )
        val mem = JSONArray(rest("GET", "/shared_members?goal_id=eq.$goalId&select=user_id"))
        val ids = (0 until mem.length()).map { mem.getJSONObject(it).getString("user_id") }
        val profs = if (ids.isEmpty()) JSONArray()
        else JSONArray(rest("GET", "/profiles?id=in.(${ids.joinToString(",")})&select=id,nick,avatar"))

        val members = HashMap<String, Member>()
        for (i in 0 until profs.length()) {
            val o = profs.getJSONObject(i)
            members[o.getString("id")] = Member(o.getString("id"), o.getString("nick"), o.getString("avatar"))
        }
        val deposits = (0 until deps.length()).map {
            val o = deps.getJSONObject(it)
            SDeposit(o.getString("id"), o.getString("user_id"), o.getLong("amount"), o.optString("note", ""), ms(o.getString("created_at")))
        }
        val messages = (0 until msgs.length()).map {
            val o = msgs.getJSONObject(it)
            Msg(o.getLong("id"), o.getString("user_id"), o.getString("body"), ms(o.getString("created_at")))
        }.reversed()
        val reactions: Map<String, List<String>> = try {
            val r = JSONArray(rest("GET", "/shared_reactions?goal_id=eq.$goalId&select=deposit_id,user_id"))
            val m = HashMap<String, MutableList<String>>()
            for (i in 0 until r.length()) {
                val o = r.getJSONObject(i)
                m.getOrPut(o.getString("deposit_id")) { mutableListOf() }.add(o.getString("user_id"))
            }
            m
        } catch (e: ApiException) {
            emptyMap()
        }
        return GoalDetail(goalId, deposits, messages, members, reactions)
    }

    suspend fun addDeposit(goalId: String, amount: Long, note: String) {
        session.token()
        val body = JSONObject().put("goal_id", goalId).put("user_id", session.userId)
            .put("amount", amount).put("note", note).toString()
        rest("POST", "/shared_deposits", body, "return=minimal")
    }

    suspend fun setReaction(goalId: String, depositId: String, on: Boolean) {
        session.token()
        val uid = session.userId
        if (on) {
            val body = JSONObject().put("deposit_id", depositId).put("user_id", uid)
                .put("goal_id", goalId).put("emoji", "👏").toString()
            rest("POST", "/shared_reactions", body, "return=minimal")
        } else {
            rest("DELETE", "/shared_reactions?deposit_id=eq.$depositId&user_id=eq.$uid", null, "return=minimal")
        }
    }

    suspend fun sendMessage(goalId: String, text: String) {
        session.token()
        val body = JSONObject().put("goal_id", goalId).put("user_id", session.userId)
            .put("body", text).toString()
        rest("POST", "/messages", body, "return=minimal")
    }
}

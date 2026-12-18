package com.example.piggybank.data

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity
data class Goal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val emoji: String,
    val target: Long,
    val imagePath: String?,
    val coverIndex: Int,
    val category: String,
    val createdAt: Long,
    val dueAt: Long? = null
)

@Entity
data class Deposit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goalId: Long,
    val amount: Long,
    val createdAt: Long,
    val note: String = ""
)

@Entity
data class AutoRule(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goalId: Long,
    val amount: Long,
    val periodDays: Int,
    val nextAt: Long
)

@Entity
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val costPerDay: Long,
    val startedAt: Long
)

/** Полученная награда за задание: одно задание в одном периоде = одна запись. */
@Entity
data class Claim(
    @PrimaryKey val claimKey: String,
    val points: Int,
    val claimedAt: Long,
    val itemId: Int
)

@Dao
interface PiggyDao {
    @Query("SELECT * FROM Goal ORDER BY createdAt DESC")
    fun goals(): Flow<List<Goal>>

    @Query("SELECT * FROM Deposit ORDER BY createdAt DESC")
    fun deposits(): Flow<List<Deposit>>

    @Query("SELECT * FROM AutoRule ORDER BY id")
    fun rules(): Flow<List<AutoRule>>

    @Query("SELECT * FROM AutoRule")
    suspend fun rulesNow(): List<AutoRule>

    @Query("SELECT * FROM Habit ORDER BY startedAt DESC")
    fun habits(): Flow<List<Habit>>

    @Query("SELECT * FROM Claim ORDER BY claimedAt DESC")
    fun claims(): Flow<List<Claim>>

    @Insert
    suspend fun insertGoal(goal: Goal): Long

    @Insert
    suspend fun insertDeposit(d: Deposit)

    @Insert
    suspend fun insertRule(r: AutoRule)

    @Insert
    suspend fun insertHabit(h: Habit)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertClaim(c: Claim)

    @Update
    suspend fun updateRule(r: AutoRule)

    @Query("DELETE FROM Goal WHERE id = :id")
    suspend fun deleteGoal(id: Long)

    @Query("DELETE FROM Deposit WHERE goalId = :goalId")
    suspend fun deleteDepositsOf(goalId: Long)

    @Query("DELETE FROM Deposit WHERE id = :id")
    suspend fun deleteDeposit(id: Long)

    @Query("DELETE FROM AutoRule WHERE goalId = :goalId")
    suspend fun deleteRulesOf(goalId: Long)

    @Query("DELETE FROM AutoRule WHERE id = :id")
    suspend fun deleteRule(id: Long)

    @Query("DELETE FROM Habit WHERE id = :id")
    suspend fun deleteHabit(id: Long)
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE Goal ADD COLUMN dueAt INTEGER")
    }
}

@Database(
    entities = [Goal::class, Deposit::class, AutoRule::class, Habit::class, Claim::class],
    version = 4,
    exportSchema = false
)
abstract class PiggyDb : RoomDatabase() {
    abstract fun dao(): PiggyDao

    companion object {
        @Volatile private var instance: PiggyDb? = null
        fun get(context: Context): PiggyDb = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, PiggyDb::class.java, "piggy.db"
            ).addMigrations(MIGRATION_3_4).fallbackToDestructiveMigration().build().also { instance = it }
        }
    }
}

package com.quillwrite.app.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.ZoneId

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val input: String,
    val output: String,
    val detail: String,
    val createdAt: Long
)

@Dao
interface HistoryDao {
    @Query("SELECT * FROM history WHERE createdAt >= :from AND createdAt < :until ORDER BY createdAt DESC")
    fun observeRange(from: Long, until: Long): Flow<List<HistoryEntity>>

    @Insert
    suspend fun insert(item: HistoryEntity)

    @Query("DELETE FROM history WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM history WHERE createdAt >= :from AND createdAt < :until")
    suspend fun deleteRange(from: Long, until: Long)

    @Query("DELETE FROM history")
    suspend fun deleteAll()
}

@Database(entities = [HistoryEntity::class], version = 1, exportSchema = false)
abstract class HistoryDatabase : RoomDatabase() {
    abstract fun historyDao(): HistoryDao
}

data class RestoreDraft(
    val type: HistoryType,
    val input: String,
    val output: String,
    val detail: String
)

class HistoryRepository(context: Context) {
    private val dao = Room.databaseBuilder(
        context,
        HistoryDatabase::class.java,
        "redraft-history.db"
    ).build().historyDao()

    fun observe(period: HistoryPeriod): Flow<List<HistoryEntity>> {
        val (from, until) = period.bounds()
        return dao.observeRange(from, until)
    }

    suspend fun add(type: HistoryType, input: String, output: String, detail: String) {
        if (input.isBlank() || output.isBlank()) return
        withContext(Dispatchers.IO) {
            dao.insert(
                HistoryEntity(
                    type = type.id,
                    input = input,
                    output = output,
                    detail = detail,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun delete(id: Long) = withContext(Dispatchers.IO) { dao.delete(id) }

    suspend fun deletePeriod(period: HistoryPeriod) = withContext(Dispatchers.IO) {
        if (period == HistoryPeriod.ALL) {
            dao.deleteAll()
        } else {
            val (from, until) = period.bounds()
            dao.deleteRange(from, until)
        }
    }
}

fun HistoryPeriod.bounds(): Pair<Long, Long> {
    val zone = ZoneId.systemDefault()
    val today = LocalDate.now(zone)
    val startOfToday = today.atStartOfDay(zone).toInstant().toEpochMilli()
    val now = System.currentTimeMillis()
    return when (this) {
        HistoryPeriod.YESTERDAY -> {
            val start = today.minusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
            start to startOfToday
        }
        HistoryPeriod.LAST_7_DAYS ->
            today.minusDays(6).atStartOfDay(zone).toInstant().toEpochMilli() to now
        HistoryPeriod.LAST_MONTH ->
            today.minusDays(29).atStartOfDay(zone).toInstant().toEpochMilli() to now
        HistoryPeriod.ALL -> 0L to Long.MAX_VALUE
    }
}

fun HistoryEntity.historyType(): HistoryType =
    HistoryType.entries.firstOrNull { it.id == type } ?: HistoryType.REWRITE

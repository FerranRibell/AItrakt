package com.ribell.aitrakt.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ribell.aitrakt.data.local.entities.HistoryEntity
import com.ribell.aitrakt.data.local.entities.HistoryWithMedia
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: List<HistoryEntity>)

    @Query("SELECT * FROM history ORDER BY watchedAt DESC")
    fun getHistory(): Flow<List<HistoryEntity>>

    @Query(
        """
        SELECT h.*
        FROM history h
        LEFT JOIN media m ON h.mediaTraktId = m.traktId
        GROUP BY COALESCE(m.showTraktId, h.mediaTraktId)
        HAVING h.watchedAt = MAX(h.watchedAt)
        ORDER BY h.watchedAt DESC
    """
    )
    fun getHistoryGroupedByShow(): Flow<List<HistoryWithMedia>>

    @Query("SELECT COUNT(*) FROM history")
    suspend fun getHistoryCount(): Int

    @Query("DELETE FROM history")
    suspend fun clearHistory()
}

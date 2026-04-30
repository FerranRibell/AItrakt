package com.ribell.aitrakt.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ribell.aitrakt.data.local.entities.WatchlistEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WatchlistDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWatchlist(watchlist: List<WatchlistEntity>)

    @Query("SELECT * FROM watchlist ORDER BY rank ASC")
    fun getWatchlist(): Flow<List<WatchlistEntity>>

    @Query("DELETE FROM watchlist")
    suspend fun clearWatchlist()
}

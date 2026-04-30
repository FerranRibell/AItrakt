package com.ribell.aitrakt.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.ribell.aitrakt.data.local.dao.ChatDao
import com.ribell.aitrakt.data.local.dao.HistoryDao
import com.ribell.aitrakt.data.local.dao.MediaDao
import com.ribell.aitrakt.data.local.dao.WatchlistDao
import com.ribell.aitrakt.data.local.entities.ChatMessageEntity
import com.ribell.aitrakt.data.local.entities.HistoryEntity
import com.ribell.aitrakt.data.local.entities.MediaEntity
import com.ribell.aitrakt.data.local.entities.WatchlistEntity

@Database(
    entities = [
        MediaEntity::class,
        HistoryEntity::class,
        WatchlistEntity::class,
        ChatMessageEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun mediaDao(): MediaDao
    abstract fun historyDao(): HistoryDao
    abstract fun watchlistDao(): WatchlistDao
    abstract fun chatDao(): ChatDao
}

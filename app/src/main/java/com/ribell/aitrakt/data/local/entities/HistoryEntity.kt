package com.ribell.aitrakt.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "history",
    foreignKeys = [
        ForeignKey(
            entity = MediaEntity::class,
            parentColumns = ["traktId"],
            childColumns = ["mediaTraktId"],
            onDelete = ForeignKey.NO_ACTION
        )
    ],
    indices = [Index(value = ["mediaTraktId"])]
)
data class HistoryEntity(
    @PrimaryKey val historyId: Long,
    val mediaTraktId: Int,
    val watchedAt: String,
    val type: String // "movie" or "episode"
)

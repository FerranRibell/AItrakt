package com.ribell.aitrakt.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "watchlist",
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
data class WatchlistEntity(
    @PrimaryKey val mediaTraktId: Int,
    val listedAt: String,
    val rank: Int,
    val type: String // "movie" or "show"
)

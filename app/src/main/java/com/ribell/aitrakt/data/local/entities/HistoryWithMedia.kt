package com.ribell.aitrakt.data.local.entities

import androidx.room.Embedded

import androidx.room.Relation

data class HistoryWithMedia(
    @Embedded val history: HistoryEntity,
    @Relation(
        parentColumn = "mediaTraktId",
        entityColumn = "traktId"
    )
    val media: MediaEntity?
)

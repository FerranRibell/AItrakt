package com.ribell.aitrakt.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "media")
data class MediaEntity(
    @PrimaryKey val traktId: Int,
    val title: String,
    val year: Int?,
    val type: String, // "movie" or "episode"
    val tmdbId: Int?,
    val imdbId: String?,
    // Episode specific info
    val season: Int? = null,
    val number: Int? = null,
    val episodeTitle: String? = null,
    val showTraktId: Int? = null, // For grouping episodes by show
    val posterPath: String? = null
)

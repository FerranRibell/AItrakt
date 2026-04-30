package com.ribell.aitrakt.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class TraktIds(
    @Json(name = "trakt") val trakt: Int,
    @Json(name = "slug") val slug: String?,
    @Json(name = "tvdb") val tvdb: Int?,
    @Json(name = "imdb") val imdb: String?,
    @Json(name = "tmdb") val tmdb: Int?,
    @Json(name = "tvrage") val tvrage: Int?
)

@JsonClass(generateAdapter = true)
data class Movie(
    @Json(name = "title") val title: String,
    @Json(name = "year") val year: Int?,
    @Json(name = "ids") val ids: TraktIds
)

@JsonClass(generateAdapter = true)
data class Show(
    @Json(name = "title") val title: String,
    @Json(name = "year") val year: Int?,
    @Json(name = "ids") val ids: TraktIds
)

@JsonClass(generateAdapter = true)
data class Episode(
    @Json(name = "season") val season: Int,
    @Json(name = "number") val number: Int,
    @Json(name = "title") val title: String?,
    @Json(name = "ids") val ids: TraktIds
)

@JsonClass(generateAdapter = true)
data class HistoryItem(
    @Json(name = "id") val id: Long,
    @Json(name = "watched_at") val watchedAt: String,
    @Json(name = "action") val action: String,
    @Json(name = "type") val type: String,
    @Json(name = "movie") val movie: Movie?,
    @Json(name = "show") val show: Show?,
    @Json(name = "episode") val episode: Episode?
)

@JsonClass(generateAdapter = true)
data class WatchlistItem(
    @Json(name = "rank") val rank: Int,
    @Json(name = "listed_at") val listedAt: String,
    @Json(name = "type") val type: String,
    @Json(name = "movie") val movie: Movie?,
    @Json(name = "show") val show: Show?
)

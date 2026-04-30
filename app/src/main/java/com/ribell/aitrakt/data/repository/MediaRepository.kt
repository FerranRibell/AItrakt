package com.ribell.aitrakt.data.repository

import android.util.Log
import com.ribell.aitrakt.BuildConfig
import com.ribell.aitrakt.data.local.dao.HistoryDao
import com.ribell.aitrakt.data.local.dao.MediaDao
import com.ribell.aitrakt.data.local.dao.WatchlistDao
import com.ribell.aitrakt.data.local.entities.HistoryEntity
import com.ribell.aitrakt.data.local.entities.HistoryWithMedia
import com.ribell.aitrakt.data.local.entities.MediaEntity
import com.ribell.aitrakt.data.local.entities.WatchlistEntity
import com.ribell.aitrakt.data.remote.TmdbService
import com.ribell.aitrakt.data.remote.TraktService
import com.ribell.aitrakt.model.HistoryItem
import com.ribell.aitrakt.model.WatchlistItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

class MediaRepository(
    private val traktService: TraktService,
    private val tmdbService: TmdbService,
    private val mediaDao: MediaDao,
    private val historyDao: HistoryDao,
    private val watchlistDao: WatchlistDao
) {
    val history: Flow<List<HistoryWithMedia>> = historyDao.getHistoryGroupedByShow()

    val watchlist: Flow<List<Pair<WatchlistEntity, MediaEntity?>>> = combine(
        watchlistDao.getWatchlist(),
        mediaDao.getAllMedia()
    ) { watchlist, media ->
        watchlist.map { w ->
            w to media.find { m -> m.traktId == w.mediaTraktId }
        }
    }

    suspend fun getLocalHistoryCount(): Int = historyDao.getHistoryCount()

    suspend fun syncHistory(token: String, clientId: String, lastSync: String? = null) {
        try {
            val startAt = lastSync ?: ZonedDateTime.now()
                .minus(1, ChronoUnit.YEARS)
                .format(DateTimeFormatter.ISO_INSTANT)

            Log.d("MediaRepository", "Syncing history since $startAt...")

            val remoteHistory = traktService.getHistory(
                token = "Bearer $token",
                clientId = clientId,
                limit = 500,
                startAt = startAt
            )

            Log.d("MediaRepository", "Fetched ${remoteHistory.size} history items from Trakt")

            if (remoteHistory.isEmpty()) {
                Log.d("MediaRepository", "No new history items to sync")
                return
            }

            val mediaToInsert = mutableListOf<MediaEntity>()
            val mediaToUpdate = mutableListOf<MediaEntity>()
            val historyEntities = mutableListOf<HistoryEntity>()

            val existingMedia = mediaDao.getAllMedia().first()
            val existingMediaMap = existingMedia.associateBy { it.traktId }

            remoteHistory.forEach { item ->
                val media = extractMedia(item)
                media?.let { entity ->
                    val cachedMedia = existingMediaMap[entity.traktId]

                    val posterPath = if (cachedMedia?.posterPath == null && entity.tmdbId != null) {
                        try {
                            if (entity.type == "movie") {
                                tmdbService.getMovie(
                                    entity.tmdbId,
                                    BuildConfig.TMDB_API_KEY
                                ).posterPath
                            } else {
                                tmdbService.getShow(
                                    entity.tmdbId,
                                    BuildConfig.TMDB_API_KEY
                                ).posterPath
                            }
                        } catch (_: Exception) {
                            null
                        }
                    } else cachedMedia?.posterPath

                    val finalEntity = entity.copy(posterPath = posterPath)

                    if (cachedMedia == null) {
                        mediaToInsert.add(finalEntity)
                    } else if (finalEntity != cachedMedia) {
                        mediaToUpdate.add(finalEntity)
                    }

                    historyEntities.add(
                        HistoryEntity(
                            historyId = item.id,
                            mediaTraktId = entity.traktId,
                            watchedAt = item.watchedAt,
                            type = item.type
                        )
                    )
                }
            }

            if (mediaToInsert.isNotEmpty()) {
                Log.d("MediaRepository", "Inserting ${mediaToInsert.size} new media items")
                mediaDao.insertMedia(mediaToInsert)
            }
            if (mediaToUpdate.isNotEmpty()) {
                Log.d("MediaRepository", "Updating ${mediaToUpdate.size} existing media items")
                mediaDao.updateMedia(mediaToUpdate)
            }

            if (lastSync == null) {
                Log.d("MediaRepository", "Full sync: clearing old history")
                historyDao.clearHistory()
            }

            historyDao.insertHistory(historyEntities)
            Log.d("MediaRepository", "History sync complete")
        } catch (e: Exception) {
            Log.e("MediaRepository", "History sync failed", e)
        }
    }

    suspend fun syncWatchlist(token: String, clientId: String) {
        try {
            Log.d("MediaRepository", "Syncing watchlist...")
            val remoteWatchlist = traktService.getWatchlist("Bearer $token", clientId)
            Log.d("MediaRepository", "Fetched ${remoteWatchlist.size} watchlist items")

            if (remoteWatchlist.isEmpty()) return

            val mediaToInsert = mutableListOf<MediaEntity>()
            val mediaToUpdate = mutableListOf<MediaEntity>()
            val watchlistEntities = mutableListOf<WatchlistEntity>()

            val existingMedia = mediaDao.getAllMedia().first()
            val existingMediaMap = existingMedia.associateBy { it.traktId }

            remoteWatchlist.forEach { item ->
                val media = extractMediaFromWatchlist(item)
                media?.let { entity ->
                    val cachedMedia = existingMediaMap[entity.traktId]

                    val posterPath = if (cachedMedia?.posterPath == null && entity.tmdbId != null) {
                        try {
                            if (entity.type == "movie") {
                                tmdbService.getMovie(
                                    entity.tmdbId,
                                    BuildConfig.TMDB_API_KEY
                                ).posterPath
                            } else {
                                tmdbService.getShow(
                                    entity.tmdbId,
                                    BuildConfig.TMDB_API_KEY
                                ).posterPath
                            }
                        } catch (_: Exception) {
                            null
                        }
                    } else cachedMedia?.posterPath

                    val finalEntity = entity.copy(posterPath = posterPath)

                    if (cachedMedia == null) {
                        mediaToInsert.add(finalEntity)
                    } else if (finalEntity != cachedMedia) {
                        mediaToUpdate.add(finalEntity)
                    }

                    watchlistEntities.add(
                        WatchlistEntity(
                            mediaTraktId = entity.traktId,
                            listedAt = item.listedAt,
                            rank = item.rank,
                            type = item.type
                        )
                    )
                }
            }

            if (mediaToInsert.isNotEmpty()) mediaDao.insertMedia(mediaToInsert)
            if (mediaToUpdate.isNotEmpty()) mediaDao.updateMedia(mediaToUpdate)

            watchlistDao.clearWatchlist()
            watchlistDao.insertWatchlist(watchlistEntities)
            Log.d("MediaRepository", "Watchlist sync complete")
        } catch (e: Exception) {
            Log.e("MediaRepository", "Watchlist sync failed", e)
        }
    }

    private fun extractMedia(item: HistoryItem): MediaEntity? {
        return when (item.type) {
            "movie" -> item.movie?.let {
                MediaEntity(
                    traktId = it.ids.trakt,
                    title = it.title,
                    year = it.year,
                    type = "movie",
                    tmdbId = it.ids.tmdb,
                    imdbId = it.ids.imdb
                )
            }

            "episode" -> item.episode?.let { ep ->
                MediaEntity(
                    traktId = ep.ids.trakt,
                    title = item.show?.title ?: "Unknown Show",
                    year = item.show?.year,
                    type = "episode",
                    tmdbId = item.show?.ids?.tmdb ?: ep.ids.tmdb,
                    imdbId = item.show?.ids?.imdb ?: ep.ids.imdb,
                    season = ep.season,
                    number = ep.number,
                    episodeTitle = ep.title,
                    showTraktId = item.show?.ids?.trakt
                )
            }

            else -> null
        }
    }

    private fun extractMediaFromWatchlist(item: WatchlistItem): MediaEntity? {
        return when (item.type) {
            "movie" -> item.movie?.let {
                MediaEntity(
                    traktId = it.ids.trakt,
                    title = it.title,
                    year = it.year,
                    type = "movie",
                    tmdbId = it.ids.tmdb,
                    imdbId = it.ids.imdb
                )
            }

            "show" -> item.show?.let {
                MediaEntity(
                    traktId = it.ids.trakt,
                    title = it.title,
                    year = it.year,
                    type = "show",
                    tmdbId = it.ids.tmdb,
                    imdbId = it.ids.imdb
                )
            }

            else -> null
        }
    }
}

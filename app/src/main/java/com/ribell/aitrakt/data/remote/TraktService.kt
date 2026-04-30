package com.ribell.aitrakt.data.remote

import com.ribell.aitrakt.model.HistoryItem
import com.ribell.aitrakt.model.WatchlistItem
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface TraktService {

    @GET("sync/history")
    suspend fun getHistory(
        @Header("Authorization") token: String,
        @Header("trakt-api-key") clientId: String,
        @Header("trakt-api-version") version: String = "2",
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50,
        @Query("extended") extended: String = "full",
        @Query("start_at") startAt: String? = null
    ): List<HistoryItem>

    @GET("sync/watchlist")
    suspend fun getWatchlist(
        @Header("Authorization") token: String,
        @Header("trakt-api-key") clientId: String,
        @Header("trakt-api-version") version: String = "2",
        @Query("extended") extended: String = "full"
    ): List<WatchlistItem>
}

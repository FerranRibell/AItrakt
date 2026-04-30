package com.ribell.aitrakt.ui.screens.dashboard

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ribell.aitrakt.BuildConfig
import com.ribell.aitrakt.data.local.UserPreferences
import com.ribell.aitrakt.data.repository.MediaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class DashboardViewModel(
    private val mediaRepository: MediaRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val monthYearFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    val historyGrouped = mediaRepository.history.map { list ->
        Log.d("DashboardViewModel", "History flow emitted ${list.size} items")

        // Group by month/year for the final display
        list.groupBy { historyWithMedia ->
            try {
                val zonedDateTime = ZonedDateTime.parse(historyWithMedia.history.watchedAt)
                zonedDateTime.format(monthYearFormatter)
            } catch (_: Exception) {
                "Unknown Date"
            }
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyMap()
    )

    init {
        Log.d("DashboardViewModel", "Initializing DashboardViewModel")
        refreshData()
    }

    fun refreshData() {
        viewModelScope.launch {
            Log.d("DashboardViewModel", "Refreshing data...")
            val token = userPreferences.traktAccessToken.first()
            val lastSync = userPreferences.lastHistorySync.first()

            if (token != null) {
                _isLoading.value = true
                val localCount = mediaRepository.getLocalHistoryCount()
                val effectiveLastSync = if (localCount == 0) null else lastSync

                Log.d(
                    "DashboardViewModel",
                    "Token found. Local count: $localCount. Effective last sync: $effectiveLastSync"
                )

                try {
                    mediaRepository.syncHistory(
                        token,
                        BuildConfig.TRAKT_CLIENT_ID,
                        effectiveLastSync
                    )
                    mediaRepository.syncWatchlist(token, BuildConfig.TRAKT_CLIENT_ID)

                    // Update last sync time
                    val now = ZonedDateTime.now().format(DateTimeFormatter.ISO_INSTANT)
                    userPreferences.saveLastHistorySync(now)
                    Log.d("DashboardViewModel", "Sync successful, saved last sync: $now")
                } catch (e: Exception) {
                    Log.e("DashboardViewModel", "Error syncing data", e)
                } finally {
                    _isLoading.value = false
                }
            } else {
                Log.w("DashboardViewModel", "No Trakt token found")
            }
            Log.d("DashboardViewModel", "Refresh data routine complete")
        }
    }
}

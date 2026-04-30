package com.ribell.aitrakt.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

class UserPreferences(private val context: Context) {

    companion object {
        private val TRAKT_ACCESS_TOKEN = stringPreferencesKey("trakt_access_token")
        private val TRAKT_REFRESH_TOKEN = stringPreferencesKey("trakt_refresh_token")
        private val GOOGLE_USER_NAME = stringPreferencesKey("google_user_name")
        private val GOOGLE_USER_EMAIL = stringPreferencesKey("google_user_email")
        private val LAST_HISTORY_SYNC = stringPreferencesKey("last_history_sync")
    }

    val lastHistorySync: Flow<String?> = context.dataStore.data
        .map { preferences -> preferences[LAST_HISTORY_SYNC] }

    suspend fun saveLastHistorySync(timestamp: String) {
        context.dataStore.edit { preferences ->
            preferences[LAST_HISTORY_SYNC] = timestamp
        }
    }

    val traktAccessToken: Flow<String?> = context.dataStore.data
        .map { preferences -> preferences[TRAKT_ACCESS_TOKEN] }

    suspend fun saveTraktTokens(accessToken: String, refreshToken: String) {
        context.dataStore.edit { preferences ->
            preferences[TRAKT_ACCESS_TOKEN] = accessToken
            preferences[TRAKT_REFRESH_TOKEN] = refreshToken
        }
    }

    suspend fun saveGoogleUser(name: String?, email: String?) {
        context.dataStore.edit { preferences ->
            name?.let { preferences[GOOGLE_USER_NAME] = it }
            email?.let { preferences[GOOGLE_USER_EMAIL] = it }
        }
    }
}

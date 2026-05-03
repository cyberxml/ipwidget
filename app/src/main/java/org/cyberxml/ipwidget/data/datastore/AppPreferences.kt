package org.cyberxml.ipwidget.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class AppPreferences(private val context: Context) {

    companion object {
        private val REFRESH_INTERVAL_KEY = intPreferencesKey("refresh_interval_minutes")
        private const val DEFAULT_REFRESH_INTERVAL = 15
    }

    val refreshInterval: Flow<Int> = context.dataStore.data
        .map { preferences ->
            preferences[REFRESH_INTERVAL_KEY] ?: DEFAULT_REFRESH_INTERVAL
        }

    suspend fun setRefreshInterval(minutes: Int) {
        context.dataStore.edit { preferences ->
            preferences[REFRESH_INTERVAL_KEY] = minutes
        }
    }
}

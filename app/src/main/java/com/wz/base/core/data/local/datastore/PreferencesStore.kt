package com.wz.base.core.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

/**
 * Typed access to a [DataStore] for a single string key. Reads tolerate [IOException]
 * (emit default); writes propagate errors to the caller to be handled/retried.
 */
class PreferencesStore(
    private val dataStore: DataStore<Preferences>,
    private val key: Preferences.Key<String>,
    private val defaultValue: String,
) {
    val value: Flow<String> =
        dataStore.data
            .catch { throwable ->
                if (throwable is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw throwable
                }
            }.map { it[key] ?: defaultValue }

    suspend fun set(value: String) {
        dataStore.edit { it[key] = value }
    }
}

object PreferencesKeys {
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val LOCALE_TAG = stringPreferencesKey("locale_tag")
    val ONBOARDING_DONE = stringPreferencesKey("onboarding_done")
    val LAUNCH_COUNT = stringPreferencesKey("launch_count")
    val RATE_PROMPTED = stringPreferencesKey("rate_prompted")
    val PREMIUM_CACHED = stringPreferencesKey("premium_cached")
    val UNLOCKED_CONTENT_IDS = stringSetPreferencesKey("unlocked_content_ids")
}

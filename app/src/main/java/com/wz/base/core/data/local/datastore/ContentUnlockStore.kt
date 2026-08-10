package com.wz.base.core.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Set of content item ids the user has unlocked by watching a rewarded ad to completion.
 * Persisted on device; the store is the source of truth for the unlocked state — it is only
 * ever written (unlocked ids are never removed).
 */
interface ContentUnlockStore {
    suspend fun read(): Set<String>

    suspend fun unlock(itemId: String)
}

/**
 * Preferences DataStore-backed [ContentUnlockStore]. Reads tolerate [IOException] (emit empty
 * set); writes propagate errors to the caller.
 */
@Singleton
class DefaultContentUnlockStore
    @Inject
    constructor(
        private val dataStore: DataStore<Preferences>,
    ) : ContentUnlockStore {
        override suspend fun read(): Set<String> =
            dataStore.data
                .catch { throwable ->
                    if (throwable is IOException) {
                        emit(emptyPreferences())
                    } else {
                        throw throwable
                    }
                }.map { it[PreferencesKeys.UNLOCKED_CONTENT_IDS] ?: emptySet() }
                .first()

        override suspend fun unlock(itemId: String) {
            dataStore.edit { preferences ->
                val current = preferences[PreferencesKeys.UNLOCKED_CONTENT_IDS] ?: emptySet()
                preferences[PreferencesKeys.UNLOCKED_CONTENT_IDS] = current + itemId
            }
        }
    }

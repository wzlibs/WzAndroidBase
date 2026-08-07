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
 * Last known premium state persisted on device. Serves as a fallback when Google Play sync is
 * unavailable (SDD §4: applied on app start, overwritten once a sync result arrives).
 */
interface PremiumCacheStore {
    suspend fun read(): Boolean?

    suspend fun write(value: Boolean)
}

/**
 * Preferences DataStore-backed [PremiumCacheStore]. Reads tolerate [IOException] (emit null);
 * writes propagate errors to the caller.
 */
@Singleton
class DefaultPremiumCacheStore
    @Inject
    constructor(
        private val dataStore: DataStore<Preferences>,
    ) : PremiumCacheStore {
        override suspend fun read(): Boolean? =
            dataStore.data
                .catch { throwable ->
                    if (throwable is IOException) {
                        emit(emptyPreferences())
                    } else {
                        throw throwable
                    }
                }.map { it[PreferencesKeys.PREMIUM_CACHED]?.toBoolean() }
                .first()

        override suspend fun write(value: Boolean) {
            dataStore.edit { it[PreferencesKeys.PREMIUM_CACHED] = value.toString() }
        }
    }

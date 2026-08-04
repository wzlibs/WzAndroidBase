package com.wavez.base.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.wavez.base.common.Logger
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class PreferencesStore(
    private val dataStore: DataStore<Preferences>,
    private val logger: Logger = NoOpLogger,
) {

    fun <T> observe(key: Preferences.Key<T>, defaultValue: T): Flow<T> =
        dataStore.data
            .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
            .map { preferences -> preferences[key] ?: defaultValue }

    suspend fun <T> set(key: Preferences.Key<T>, value: T) {
        try {
            dataStore.edit { preferences -> preferences[key] = value }
        } catch (e: IOException) {
            // Best-effort write, mirroring the graceful degradation of observe(): a failed write
            // must not crash callers (e.g. EntitlementRepositoryImpl.applyPurchases() right after
            // a successful purchase). The value simply stays unpersisted.
            logger.e(TAG, "Failed to persist preferences key ${key.name}", e)
        }
    }

    suspend fun remove(key: Preferences.Key<*>) {
        try {
            dataStore.edit { preferences -> preferences.remove(key) }
        } catch (e: IOException) {
            logger.e(TAG, "Failed to remove preferences key ${key.name}", e)
        }
    }

    private companion object {
        const val TAG = "PreferencesStore"

        val NoOpLogger = object : Logger {
            override fun d(tag: String, message: String) = Unit
            override fun w(tag: String, message: String) = Unit
            override fun e(tag: String, message: String, throwable: Throwable?) = Unit
        }
    }
}

package com.wz.base.core.data.local.datastore

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The single Preferences DataStore instance for the app. All modules share this one file.
 */
val Context.settingsDataStore by preferencesDataStore(name = "wz_settings")

/**
 * Provides access to the app's Preferences DataStore.
 */
@Singleton
class DataStoreConfig
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) {
        val dataStore = context.settingsDataStore

        suspend fun update(transform: suspend (MutablePreferences) -> Unit) {
            dataStore.edit { transform(it) }
        }
    }

package com.wz.base.core.remoteconfig

import android.content.Context
import androidx.core.content.edit
import com.wz.base.core.common.LogcatLogger
import com.wz.base.core.common.Logger
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.mapNotNull
import javax.inject.Inject
import javax.inject.Singleton

/**
 * [RemoteConfigStore] backed by app SharedPreferences. Keeps an in-memory snapshot in sync with disk
 * so reads are synchronous and changes are observable, while surviving process restarts.
 */
@Singleton
class SharedPreferencesRemoteConfigStore
    @Inject
    constructor(
        @ApplicationContext context: Context,
        private val logger: Logger = LogcatLogger(),
    ) : RemoteConfigStore {
        private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
        private val snapshot = MutableStateFlow(preferences.all.mapValues { it.value.toString() })

        init {
            logger.d(TAG, "init: loaded ${snapshot.value.size} cached keys - ${snapshot.value.keys}")
        }

        override fun getBoolean(
            key: String,
            default: Boolean,
        ): Boolean = snapshot.value[key]?.toBooleanStrictOrNull() ?: default

        override fun getString(
            key: String,
            default: String,
        ): String = snapshot.value[key] ?: default

        override fun getLong(
            key: String,
            default: Long,
        ): Long = snapshot.value[key]?.toLongOrNull() ?: default

        override fun observeString(key: String): Flow<String> = snapshot.mapNotNull { it[key] }

        override fun saveAll(values: Map<String, String>) {
            logger.d(TAG, "saveAll: ${values.size} keys - ${values.keys}")
            snapshot.value += values
            values.forEach { (key, value) -> preferences.edit { putString(key, value) } }
        }

        private companion object {
            const val PREFERENCES_NAME = "remote_config"
            const val TAG = "RemoteConfigStore"
        }
    }

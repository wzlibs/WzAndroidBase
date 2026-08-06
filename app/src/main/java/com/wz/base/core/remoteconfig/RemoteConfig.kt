package com.wz.base.core.remoteconfig

import kotlinx.coroutines.flow.Flow

/**
 * Remote configuration seam backed by Firebase Remote Config. Fetched values are cached in
 * [RemoteConfigStore] (SharedPreferences) so reads return the cache; [refresh] pulls fresh values.
 */
interface RemoteConfig {
    suspend fun getBoolean(
        key: String,
        default: Boolean,
    ): Boolean

    suspend fun getString(
        key: String,
        default: String,
    ): String

    suspend fun getLong(
        key: String,
        default: Long,
    ): Long

    /**
     * Emits the current value for [key] whenever it changes after [refresh].
     */
    fun observeBoolean(
        key: String,
        default: Boolean,
    ): Flow<Boolean>

    /**
     * Fetches and activates remote values. Errors are swallowed (keep cached/defaults).
     */
    suspend fun refresh()
}

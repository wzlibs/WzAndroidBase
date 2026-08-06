package com.wz.base.core.remoteconfig

import kotlinx.coroutines.flow.Flow

/**
 * SharedPreferences-backed cache of Remote Config values — the app's synchronous source of truth.
 * Fetched values are saved here ([saveAll]) so they apply immediately on startup from cache and are
 * re-applied after each fetch. Reads are synchronous; missing keys fall back to [default].
 */
interface RemoteConfigStore {
    fun getBoolean(
        key: String,
        default: Boolean,
    ): Boolean

    fun getString(
        key: String,
        default: String,
    ): String

    fun getLong(
        key: String,
        default: Long,
    ): Long

    /**
     * Emits the value for [key] whenever it becomes available or changes (never emits a null).
     */
    fun observeString(key: String): Flow<String>

    /**
     * Persists fetched Remote Config values (raw strings) and makes them immediately readable.
     */
    fun saveAll(values: Map<String, String>)
}

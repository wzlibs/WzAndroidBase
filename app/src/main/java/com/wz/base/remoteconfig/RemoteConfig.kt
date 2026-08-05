package com.wz.base.remoteconfig

import kotlinx.coroutines.flow.Flow

/**
 * Remote configuration seam. The app provides a real implementation (e.g. Firebase Remote
 * Config); when absent, [NoOpRemoteConfig] returns defaults so the base runs standalone.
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
     * Fetches and activates remote values. Errors are swallowed (keep defaults).
     */
    suspend fun refresh()
}

/**
 * No-op default: returns defaults, never changes. Used when no real config provider is bound.
 */
class NoOpRemoteConfig : RemoteConfig {
    override suspend fun getBoolean(
        key: String,
        default: Boolean,
    ): Boolean = default

    override suspend fun getString(
        key: String,
        default: String,
    ): String = default

    override suspend fun getLong(
        key: String,
        default: Long,
    ): Long = default

    override fun observeBoolean(
        key: String,
        default: Boolean,
    ): Flow<Boolean> = kotlinx.coroutines.flow.flowOf(default)

    override suspend fun refresh() = Unit
}

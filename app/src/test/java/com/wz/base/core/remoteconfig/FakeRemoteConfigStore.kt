package com.wz.base.core.remoteconfig

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map

/**
 * In-memory [RemoteConfigStore] test double, mirroring [SharedPreferencesRemoteConfigStore].
 */
class FakeRemoteConfigStore(
    values: Map<String, String> = emptyMap(),
) : RemoteConfigStore {
    private val snapshot = MutableStateFlow(values)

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

    override fun observeString(key: String): Flow<String> =
        snapshot
            .map { it[key] }
            .filterNotNull()

    override fun saveAll(values: Map<String, String>) {
        snapshot.value = snapshot.value + values
    }
}

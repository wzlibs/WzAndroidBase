package com.wz.base.core.remoteconfig

import com.wz.base.core.common.Logger
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton
import com.google.firebase.remoteconfig.FirebaseRemoteConfig as FirebaseConfig

/**
 * [RemoteConfig] backed by Firebase Remote Config. [refresh] fetches and saves every known key into
 * [RemoteConfigStore] (SharedPreferences cache); reads go through the cache, so values cached by a
 * previous session apply on startup before the first fetch of the session completes.
 */
@Singleton
class FirebaseRemoteConfig
    @Inject
    constructor(
        private val store: RemoteConfigStore,
        private val logger: Logger,
    ) : RemoteConfig {
        private val remoteConfig: FirebaseConfig = FirebaseConfig.getInstance()

        override suspend fun getBoolean(
            key: String,
            default: Boolean,
        ): Boolean = store.getBoolean(key, default)

        override suspend fun getString(
            key: String,
            default: String,
        ): String = store.getString(key, default)

        override suspend fun getLong(
            key: String,
            default: Long,
        ): Long = store.getLong(key, default)

        override fun observeBoolean(
            key: String,
            default: Boolean,
        ): Flow<Boolean> =
            store
                .observeString(key)
                .map { it.toBooleanStrictOrNull() ?: default }
                .onStart { emit(store.getBoolean(key, default)) }

        override suspend fun refresh() {
            logger.i(TAG, "refresh started")
            try {
                val activated = remoteConfig.fetchAndActivate().await()
                logger.i(TAG, "fetchAndActivate result: $activated")
                val values = remoteConfig.getKeysByPrefix("").associateWith { remoteConfig.getString(it) }
                logger.d(TAG, "keys from Firebase: ${values.size} - ${values.keys}")
                store.saveAll(values)
                logger.i(TAG, "saved ${values.size} keys to store")
            } catch (e: Exception) {
                // Fetch/activation failed — keep cached values.
                logger.e(TAG, "refresh failed: ${e.message}", e)
            }
        }

        private companion object {
            const val TAG = "FirebaseRemoteConfig"
        }
    }

package com.wz.base.core.remoteconfig

import com.wz.base.core.common.LogcatLogger
import com.wz.base.core.common.Logger
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Runs every registered [RemoteConfigApplier] against [store]. Called on startup (applies cached
 * SharedPreferences values) and again after [RemoteConfig.refresh] (applies fresh values).
 */
@Singleton
class RemoteConfigApplierDispatcher
    @Inject
    constructor(
        private val appliers: @JvmSuppressWildcards Set<RemoteConfigApplier>,
        private val logger: Logger = LogcatLogger(),
    ) {
        fun applyAll(store: RemoteConfigStore) {
            logger.i(TAG, "applyAll started with ${appliers.size} appliers")
            appliers.forEach { it.apply(store) }
            logger.i(TAG, "applyAll finished")
        }

        private companion object {
            const val TAG = "RemoteConfigApplier"
        }
    }

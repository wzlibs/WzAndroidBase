package com.wz.base.core.remoteconfig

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
    ) {
        fun applyAll(store: RemoteConfigStore) {
            appliers.forEach { it.apply(store) }
        }
    }

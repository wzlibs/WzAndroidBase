package com.wz.base.core.ads

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * Generic seam controlling whether ads are allowed to load/show. The ads module only cares about
 * this yes/no signal — never *why* (premium entitlement, remote kill-switch, or anything else an
 * app wants to gate ads on). Apps compose their own reasons via a binding for this interface
 * (see [com.wz.base.di.AppModule]).
 */
fun interface AdServeGate {
    fun isAdsEnabled(): Boolean

    /**
     * Emits the current enabled state immediately on collection, then again whenever the state
     * changes. The default implementation emits the one-shot result of [isAdsEnabled]; reactive
     * compositions (e.g. the app-level binding) override this.
     */
    fun observeAdsEnabled(): Flow<Boolean> = flowOf(isAdsEnabled())
}

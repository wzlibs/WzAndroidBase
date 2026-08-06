package com.wz.base.core.ads

/**
 * Generic seam controlling whether ads are allowed to load/show. The ads module only cares about
 * this yes/no signal — never *why* (premium entitlement, remote kill-switch, or anything else an
 * app wants to gate ads on). Apps compose their own reasons via a binding for this interface
 * (see [com.wz.base.di.AppModule]).
 */
fun interface AdServeGate {
    fun isAdsEnabled(): Boolean
}

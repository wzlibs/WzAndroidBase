package com.wavez.base.remoteconfig

/**
 * Server-driven feature flags, surfaced as a synchronous snapshot so hot paths (e.g. an ad
 * `loadWhen` predicate) read them without a coroutine. Default-first: apps without a backend use
 * [NoOpRemoteConfig]; an app that wires a real source (Firebase Remote Config, its own server)
 * provides its own implementation through the optional Hilt binding in `di/RemoteConfigModule`.
 */
interface RemoteConfig {

    /** Fetches fresh values from the server; on failure keep the current snapshot. */
    suspend fun refresh()

    /** Synchronous flag — `false` lets an app kill all ad serving from the server side. */
    fun isAdsEnabled(): Boolean
}

/** Default: everything enabled, no server. */
class NoOpRemoteConfig : RemoteConfig {
    override suspend fun refresh() = Unit
    override fun isAdsEnabled(): Boolean = true
}

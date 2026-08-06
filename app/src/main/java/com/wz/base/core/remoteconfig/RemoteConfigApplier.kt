package com.wz.base.core.remoteconfig

/**
 * Applies a set of Remote Config values (read from [RemoteConfigStore]) to some app component.
 * Implementations are collected via Hilt `@IntoSet` and run on startup (cached values) and again
 * after each fetch (fresh values). To add a new remote config: add a key constant and register an
 * applier for it.
 */
fun interface RemoteConfigApplier {
    fun apply(store: RemoteConfigStore)
}

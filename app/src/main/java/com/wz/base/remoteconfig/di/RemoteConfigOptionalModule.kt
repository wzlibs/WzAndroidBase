package com.wz.base.remoteconfig.di

import com.wz.base.remoteconfig.RemoteConfig
import dagger.BindsOptionalOf
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Declares [RemoteConfig] as an optional binding: when the app does not bind a real
 * implementation (e.g. Firebase Remote Config), consumers receive `Optional.empty()`
 * and fall back to defaults. Real impls bind `@Binds RemoteConfig` with `@Singleton`.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RemoteConfigOptionalModule {
    @BindsOptionalOf
    abstract fun bindOptionalRemoteConfig(): RemoteConfig
}

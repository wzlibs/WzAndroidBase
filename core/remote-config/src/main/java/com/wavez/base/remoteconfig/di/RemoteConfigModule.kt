package com.wavez.base.remoteconfig.di

import com.wavez.base.remoteconfig.RemoteConfig
import dagger.BindsOptionalOf
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Declares [RemoteConfig] as an *optional* binding (same pattern as `PremiumGate` in `:core:ads`):
 * `:core:remote-config` binds no concrete default, so a consuming app can contribute its own real
 * implementation without a `[Dagger/DuplicateBindings]` conflict. Consumers inject
 * `java.util.Optional<RemoteConfig>` and fall back to [com.wavez.base.remoteconfig.NoOpRemoteConfig].
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RemoteConfigModule {
    @BindsOptionalOf
    abstract fun bindOptionalRemoteConfig(): RemoteConfig
}

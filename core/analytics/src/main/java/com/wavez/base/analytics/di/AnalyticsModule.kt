package com.wavez.base.analytics.di

import com.wavez.base.analytics.AnalyticsTracker
import dagger.BindsOptionalOf
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Declares [AnalyticsTracker] as an *optional* binding (same pattern as `PremiumGate`): no default
 * is bound here, so a consuming app can contribute its own real tracker without a
 * `[Dagger/DuplicateBindings]` conflict. Consumers inject `java.util.Optional<AnalyticsTracker>`
 * and fall back to [com.wavez.base.analytics.NoOpAnalyticsTracker].
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class AnalyticsModule {
    @BindsOptionalOf
    abstract fun bindOptionalAnalyticsTracker(): AnalyticsTracker
}

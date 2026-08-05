package com.wz.base.analytics.di

import com.wz.base.analytics.AnalyticsTracker
import dagger.BindsOptionalOf
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Declares [AnalyticsTracker] as an optional binding. Real impls bind
 * `@Binds AnalyticsTracker` with `@Singleton`.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class AnalyticsOptionalModule {
    @BindsOptionalOf
    abstract fun bindOptionalAnalyticsTracker(): AnalyticsTracker
}

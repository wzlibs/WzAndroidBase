package com.wz.base.core.analytics.di

import android.content.Context
import com.google.firebase.analytics.FirebaseAnalytics
import com.wz.base.core.analytics.AnalyticsTracker
import com.wz.base.core.analytics.FirebaseAnalyticsTracker
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Binds [FirebaseAnalyticsTracker] as the app's single [AnalyticsTracker] implementation and
 * provides the [FirebaseAnalytics] service it wraps.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class AnalyticsModule {
    @Binds
    @Singleton
    abstract fun bindAnalyticsTracker(impl: FirebaseAnalyticsTracker): AnalyticsTracker

    companion object {
        @Provides
        @Singleton
        fun provideFirebaseAnalytics(
            @ApplicationContext context: Context,
        ): FirebaseAnalytics = FirebaseAnalytics.getInstance(context)
    }
}

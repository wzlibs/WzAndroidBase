package com.wavez.wzandroidbase.di

import android.app.Activity
import android.content.Context
import com.wavez.base.ads.AdGatedNavigator
import com.wavez.base.ads.AdGateway
import com.wavez.base.common.Navigator
import com.wavez.wzandroidbase.feature.showcase.DefaultShowcaseRepository
import com.wavez.wzandroidbase.feature.showcase.IntentShowcaseNavigator
import com.wavez.wzandroidbase.feature.showcase.ShowcaseRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ActivityContext
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.components.SingletonComponent
import dagger.hilt.android.scopes.ActivityScoped
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ShowcaseRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindShowcaseRepository(implementation: DefaultShowcaseRepository): ShowcaseRepository
}

@Module
@InstallIn(ActivityComponent::class)
object ShowcaseNavigationModule {
    @Provides
    @ActivityScoped
    fun provideNavigator(
        plainNavigator: IntentShowcaseNavigator,
        adGateway: AdGateway,
        @ActivityContext context: Context,
    ): Navigator = AdGatedNavigator(
        delegate = plainNavigator,
        adGateway = adGateway,
        activity = context as Activity,
        placementId = "showcase_navigation_interstitial",
    )
}

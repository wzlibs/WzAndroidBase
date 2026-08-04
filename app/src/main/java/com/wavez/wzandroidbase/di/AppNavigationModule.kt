package com.wavez.wzandroidbase.di

import android.app.Activity
import android.content.Context
import com.wavez.base.ads.AdGatedNavigator
import com.wavez.base.ads.AdGateway
import com.wavez.base.common.Navigator
import com.wavez.wzandroidbase.navigation.AppNavigator
import com.wavez.wzandroidbase.navigation.AppTarget
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ActivityContext
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.scopes.ActivityScoped

@Module
@InstallIn(ActivityComponent::class)
object AppNavigationModule {
    @Provides
    @ActivityScoped
    fun provideNavigator(
        plainNavigator: AppNavigator,
        adGateway: AdGateway,
        @ActivityContext context: Context,
    ): Navigator = AdGatedNavigator(
        delegate = plainNavigator,
        adGateway = adGateway,
        activity = context as Activity,
        placementId = "showcase_navigation_interstitial",
        // Never gate the first-run onboarding funnel behind an ad.
        shouldGate = { target -> target != AppTarget.Onboarding },
    )
}

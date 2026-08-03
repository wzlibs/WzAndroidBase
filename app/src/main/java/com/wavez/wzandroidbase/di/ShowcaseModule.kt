package com.wavez.wzandroidbase.di

import com.wavez.base.common.Navigator
import com.wavez.wzandroidbase.feature.showcase.DefaultShowcaseRepository
import com.wavez.wzandroidbase.feature.showcase.IntentShowcaseNavigator
import com.wavez.wzandroidbase.feature.showcase.ShowcaseRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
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
abstract class ShowcaseNavigationModule {
    @Binds
    @ActivityScoped
    abstract fun bindNavigator(implementation: IntentShowcaseNavigator): Navigator
}

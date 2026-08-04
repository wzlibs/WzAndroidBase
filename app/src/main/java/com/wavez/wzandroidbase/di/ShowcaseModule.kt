package com.wavez.wzandroidbase.di

import com.wavez.wzandroidbase.feature.showcase.DefaultShowcaseRepository
import com.wavez.wzandroidbase.feature.showcase.ShowcaseRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ShowcaseModule {
    @Binds
    @Singleton
    abstract fun bindShowcaseRepository(implementation: DefaultShowcaseRepository): ShowcaseRepository
}

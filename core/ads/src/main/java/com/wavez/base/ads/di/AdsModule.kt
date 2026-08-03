package com.wavez.base.ads.di

import com.wavez.base.common.AdServingPolicy
import com.wavez.base.common.AllowAllAdServingPolicy
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AdsModule {
    @Provides
    @Singleton
    fun provideAdServingPolicy(): AdServingPolicy = AllowAllAdServingPolicy()
}

package com.wavez.base.ads.di

import com.wavez.base.ads.AdFlowGateway
import com.wavez.base.ads.AdGateway
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AdsModule {
    @Binds
    @Singleton
    abstract fun bindAdGateway(implementation: AdFlowGateway): AdGateway
}

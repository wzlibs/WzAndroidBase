package com.wz.base.ads.di

import com.wz.base.ads.AdFlowGateway
import com.wz.base.ads.AdGateway
import com.wz.base.common.PremiumGate
import dagger.Binds
import dagger.BindsOptionalOf
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Binds the ad gateway (adflow). [PremiumGate] is optional: apps with billing bind it, apps
 * without it get no premium gate (the gateway then always serves unless the kill-switch is off).
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class AdsModule {
    @BindsOptionalOf
    abstract fun bindOptionalPremiumGate(): PremiumGate

    @Binds
    @Singleton
    abstract fun bindAdGateway(impl: AdFlowGateway): AdGateway
}

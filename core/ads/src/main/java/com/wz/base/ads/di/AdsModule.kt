package com.wz.base.ads.di

import com.wz.base.ads.AdFlowGateway
import com.wz.base.ads.AdGateway
import com.wz.base.common.AllowAllPremiumGate
import com.wz.base.common.PremiumGate
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Binds the ad gateway (adflow) and a default premium gate. Apps with billing override the
 * [PremiumGate] binding; the ads module only depends on the interface.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class AdsModule {
    @Binds
    @Singleton
    abstract fun bindAdGateway(impl: AdFlowGateway): AdGateway

    @Binds
    @Singleton
    abstract fun bindPremiumGate(impl: AllowAllPremiumGate): PremiumGate
}

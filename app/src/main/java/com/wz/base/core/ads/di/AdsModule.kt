package com.wz.base.core.ads.di

import com.wz.base.core.ads.AdFlowGateway
import com.wz.base.core.ads.AdGateway
import com.wz.base.core.ads.AdServeGate
import com.wz.base.core.ads.ShowIntervalApplier
import com.wz.base.core.remoteconfig.RemoteConfigApplier
import dagger.Binds
import dagger.BindsOptionalOf
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton

/**
 * Binds the ad gateway (adflow). [AdServeGate] is optional: apps that don't bind one get an
 * always-serve gateway (see [com.wz.base.di.AppModule] for this app's own composition).
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class AdsModule {
    @BindsOptionalOf
    abstract fun bindOptionalAdServeGate(): AdServeGate

    @Binds
    @Singleton
    abstract fun bindAdGateway(impl: AdFlowGateway): AdGateway

    @Binds
    @IntoSet
    abstract fun bindShowIntervalApplier(impl: ShowIntervalApplier): RemoteConfigApplier
}

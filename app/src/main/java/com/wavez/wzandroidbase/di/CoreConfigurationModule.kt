package com.wavez.wzandroidbase.di

import com.src.billing_library.model.product.BillingProduct
import com.src.billing_library.model.product.BillingProductType
import com.wavez.base.billing.BillingProductConfig
import com.wavez.base.common.di.AppDebugLoggingEnabled
import com.wavez.base.datastore.DataStoreConfig
import com.wavez.base.network.NetworkConfig
import com.wavez.wzandroidbase.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object CoreConfigurationModule {
    @Provides
    @AppDebugLoggingEnabled
    fun provideDebugLoggingEnabled(): Boolean = BuildConfig.DEBUG

    @Provides
    @Singleton
    fun provideNetworkConfig(): NetworkConfig = NetworkConfig(
        baseUrl = "https://example.invalid/",
        debugLoggingEnabled = BuildConfig.DEBUG,
    )

    @Provides
    @Singleton
    fun provideDataStoreConfig(): DataStoreConfig = DataStoreConfig("wz_android_base.preferences_pb")

    @Provides
    @Singleton
    fun provideBillingProductConfig(): BillingProductConfig = BillingProductConfig(
        premiumProductIds = setOf("showcase_premium_monthly"),
        subs = listOf(BillingProduct("showcase_premium_monthly", BillingProductType.SUBS)),
    )
}

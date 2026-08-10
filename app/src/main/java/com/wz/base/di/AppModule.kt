package com.wz.base.di

import com.wz.base.core.ads.AdServeGate
import com.wz.base.core.common.PremiumGate
import com.wz.base.core.remoteconfig.RemoteConfig
import dagger.BindsOptionalOf
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import java.util.Optional
import javax.inject.Singleton

/**
 * App-level composition bindings that don't belong to a single feature module.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {
    /** [PremiumGate] is optional: apps that implement premium entitlement bind their own gate
     * (this app binds its cached billing gate); apps without one get no premium gate —
     * [provideAdServeGate] then only follows the remote kill-switch. */
    @BindsOptionalOf
    abstract fun bindOptionalPremiumGate(): PremiumGate

    companion object {
        /**
         * This app's composition of [AdServeGate]: ads are blocked when the remote "ads_enabled"
         * kill-switch is off, or when a bound [PremiumGate] reports premium. [PremiumGate] is optional
         * (apps without a gate default to not premium); [RemoteConfig] is always bound.
         * The `ads` package itself never references either — only this composition does.
         * [observeAdsEnabled] combines the remote-config flow with the premium flow so subscribers
         * react when either side changes.
         */
        @Provides
        @Singleton
        fun provideAdServeGate(
            premiumGate: Optional<PremiumGate>,
            remoteConfig: RemoteConfig,
        ): AdServeGate =
            object : AdServeGate {
                override fun isAdsEnabled(): Boolean {
                    val premium = premiumGate.map { it.isPremiumBlocking() }.orElse(false)
                    val remoteEnabled =
                        runCatching { runBlocking { remoteConfig.getBoolean(ADS_ENABLED_KEY, true) } }
                            .getOrDefault(true)
                    return remoteEnabled && !premium
                }

                override fun observeAdsEnabled(): Flow<Boolean> =
                    combine(
                        remoteConfig.observeBoolean(ADS_ENABLED_KEY, true),
                        premiumGate.map { it.observePremium() }.orElse(flowOf(false)),
                    ) { remoteEnabled, premium -> remoteEnabled && !premium }
                        .distinctUntilChanged()
            }

        private const val ADS_ENABLED_KEY = "ads_enabled"
    }
}

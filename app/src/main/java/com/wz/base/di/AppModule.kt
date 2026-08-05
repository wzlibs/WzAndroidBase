package com.wz.base.di

import com.wz.base.ads.AdServeGate
import com.wz.base.common.PremiumGate
import com.wz.base.remoteconfig.RemoteConfig
import dagger.BindsOptionalOf
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.runBlocking
import java.util.Optional
import javax.inject.Singleton

/**
 * App-level composition bindings that don't belong to a single feature module.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {
    /** [PremiumGate] is optional: apps with billing bind it (see `BillingModule`); apps without
     * billing get no premium gate — [provideAdServeGate] then only follows the remote kill-switch. */
    @BindsOptionalOf
    abstract fun bindOptionalPremiumGate(): PremiumGate

    companion object {
        /**
         * This app's composition of [AdServeGate]: ads are blocked when the user has a premium
         * entitlement, or the remote "ads_enabled" kill-switch is off. Neither [PremiumGate] nor
         * [RemoteConfig] need to be bound — defaults (not premium, enabled) apply automatically.
         * The `ads` package itself never references either — only this composition does.
         */
        @Provides
        @Singleton
        fun provideAdServeGate(
            premiumGate: Optional<PremiumGate>,
            remoteConfig: Optional<RemoteConfig>,
        ): AdServeGate =
            AdServeGate {
                val premium = premiumGate.map { it.isPremiumBlocking() }.orElse(false)
                val remoteEnabled =
                    remoteConfig
                        .map { runCatching { runBlocking { it.getBoolean(ADS_ENABLED_KEY, true) } }.getOrDefault(true) }
                        .orElse(true)
                remoteEnabled && !premium
            }

        private const val ADS_ENABLED_KEY = "ads_enabled"
    }
}

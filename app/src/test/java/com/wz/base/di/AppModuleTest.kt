package com.wz.base.di

import com.wz.base.ads.AdServeGate
import com.wz.base.common.PremiumGate
import com.wz.base.remoteconfig.RemoteConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Optional

class AppModuleTest {
    private class FakePremiumGate(
        private val premium: Boolean,
    ) : PremiumGate {
        override fun isPremiumBlocking(): Boolean = premium

        override fun observePremium(): Flow<Boolean> = flowOf(premium)
    }

    private class FakeRemoteConfig(
        private val adsEnabled: Boolean,
    ) : RemoteConfig {
        override suspend fun getBoolean(
            key: String,
            default: Boolean,
        ): Boolean = adsEnabled

        override suspend fun getString(
            key: String,
            default: String,
        ): String = default

        override suspend fun getLong(
            key: String,
            default: Long,
        ): Long = default

        override fun observeBoolean(
            key: String,
            default: Boolean,
        ): Flow<Boolean> = flowOf(adsEnabled)

        override suspend fun refresh() = Unit
    }

    private fun gate(
        premium: Boolean,
        remoteEnabled: Boolean,
    ): AdServeGate =
        AppModule.provideAdServeGate(
            premiumGate = Optional.of(FakePremiumGate(premium)),
            remoteConfig = Optional.of(FakeRemoteConfig(remoteEnabled)),
        )

    @Test
    fun `serves when remote enabled and not premium`() {
        assertTrue(gate(premium = false, remoteEnabled = true).isAdsEnabled())
    }

    @Test
    fun `does not serve when premium`() {
        assertFalse(gate(premium = true, remoteEnabled = true).isAdsEnabled())
    }

    @Test
    fun `does not serve when remote kill-switch off`() {
        assertFalse(gate(premium = false, remoteEnabled = false).isAdsEnabled())
    }

    @Test
    fun `does not serve when both disabled`() {
        assertFalse(gate(premium = true, remoteEnabled = false).isAdsEnabled())
    }

    @Test
    fun `serves when neither bound`() {
        val defaultGate =
            AppModule.provideAdServeGate(
                premiumGate = Optional.empty(),
                remoteConfig = Optional.empty(),
            )
        assertTrue(defaultGate.isAdsEnabled())
    }
}

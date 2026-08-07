package com.wz.base.di

import com.wz.base.core.ads.AdServeGate
import com.wz.base.core.billing.BillingPremiumGate
import com.wz.base.core.billing.BillingRepositoryImpl
import com.wz.base.core.billing.FakeBillingLibrary
import com.wz.base.core.billing.purchasedRecord
import com.wz.base.core.common.PremiumGate
import com.wz.base.core.remoteconfig.RemoteConfig
import com.src.billing_library.model.product.BillingProduct
import com.src.billing_library.model.product.BillingProductType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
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
        premium: Boolean?,
        remoteEnabled: Boolean,
    ): AdServeGate =
        AppModule.provideAdServeGate(
            premiumGate = premium?.let { Optional.of(FakePremiumGate(it)) } ?: Optional.empty(),
            remoteConfig = FakeRemoteConfig(remoteEnabled),
        )

    private fun gate(
        premiumGate: PremiumGate,
        remoteEnabled: Boolean,
    ): AdServeGate =
        AppModule.provideAdServeGate(
            premiumGate = Optional.of(premiumGate),
            remoteConfig = FakeRemoteConfig(remoteEnabled),
        )

    private suspend fun realBillingGate(ownedProductIds: List<String>): PremiumGate {
        val catalog =
            listOf(
                BillingProduct(PREMIUM_MONTHLY, BillingProductType.SUBS),
                BillingProduct(PREMIUM_LIFETIME, BillingProductType.NON_CONSUMABLE),
            )
        val repository = BillingRepositoryImpl(FakeBillingLibrary(purchaseRecords = ownedProductIds.map { purchasedRecord(it) }))
        repository.connect(catalog)
        return BillingPremiumGate(repository, setOf(PREMIUM_MONTHLY, PREMIUM_LIFETIME))
    }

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
    fun `serves when premium not bound and remote enabled`() {
        assertTrue(gate(premium = null, remoteEnabled = true).isAdsEnabled())
    }

    @Test
    fun `serves with real billing gate when not premium`() =
        runTest {
            assertTrue(gate(premiumGate = realBillingGate(ownedProductIds = emptyList()), remoteEnabled = true).isAdsEnabled())
        }

    @Test
    fun `blocks ads with real billing gate when premium`() =
        runTest {
            assertFalse(gate(premiumGate = realBillingGate(ownedProductIds = listOf(PREMIUM_MONTHLY)), remoteEnabled = true).isAdsEnabled())
        }

    private companion object {
        const val PREMIUM_MONTHLY = "premium_monthly"
        const val PREMIUM_LIFETIME = "premium_lifetime"
    }
}

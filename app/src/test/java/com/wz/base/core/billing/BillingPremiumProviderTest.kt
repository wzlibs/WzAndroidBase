package com.wz.base.core.billing

import android.app.Activity
import com.src.billing_library.model.product.BillingProduct
import com.src.billing_library.model.product.BillingProductType
import com.src.billing_library.model.purchase.PurchasedItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BillingPremiumProviderTest {
    private val premiumProductIds = setOf(PREMIUM_MONTHLY.productId, PREMIUM_LIFETIME.productId)

    /**
     * Runs a provider backed by [products] on a scope sharing the test scheduler, so
     * [advanceUntilIdle] drives the `stateIn` collection deterministically. The scope is cancelled
     * at the end to avoid leaving a never-ending collector in the test scope.
     */
    private fun runProviderTest(
        products: MutableStateFlow<List<StoreProduct>>,
        block: (BillingPremiumProvider) -> Unit,
    ) = runTest {
        val scope = CoroutineScope(this.coroutineContext + Job())
        try {
            val provider = BillingPremiumProvider(FakeBillingRepository(products), premiumProductIds, scope)
            advanceUntilIdle()
            block(provider)
        } finally {
            scope.cancel()
        }
    }

    private fun runProviderTest(
        products: List<StoreProduct>,
        block: (BillingPremiumProvider) -> Unit,
    ) = runProviderTest(MutableStateFlow(products), block)

    @Test
    fun `empty products means no query result yet`() =
        runProviderTest(emptyList()) { provider ->
            assertNull(provider.premium.value)
        }

    @Test
    fun `owned premium product means premium`() =
        runProviderTest(listOf(StoreProduct(PREMIUM_MONTHLY, detail = null, owned = true))) { provider ->
            assertEquals(true, provider.premium.value)
        }

    @Test
    fun `owned only consumable product is not premium`() =
        runProviderTest(listOf(StoreProduct(COINS, detail = null, owned = true))) { provider ->
            assertEquals(false, provider.premium.value)
        }

    @Test
    fun `owning consumable while not owning any premium product is not premium`() =
        runProviderTest(
            listOf(
                StoreProduct(PREMIUM_MONTHLY, detail = null, owned = false),
                StoreProduct(COINS, detail = null, owned = true),
            ),
        ) { provider ->
            assertEquals(false, provider.premium.value)
        }

    @Test
    fun `result flips from null to true once products arrive`() =
        runTest {
            val products = MutableStateFlow<List<StoreProduct>>(emptyList())
            val scope = CoroutineScope(this.coroutineContext + Job())
            try {
                val provider = BillingPremiumProvider(FakeBillingRepository(products), premiumProductIds, scope)
                advanceUntilIdle()
                assertNull(provider.premium.value)

                products.value = listOf(StoreProduct(PREMIUM_LIFETIME, detail = null, owned = true))
                advanceUntilIdle()

                assertEquals(true, provider.premium.value)
            } finally {
                scope.cancel()
            }
        }

    private class FakeBillingRepository(
        products: MutableStateFlow<List<StoreProduct>>,
    ) : BillingRepository {
        override val products: StateFlow<List<StoreProduct>> = products

        override val purchaseEvents: Flow<PurchaseEvent> = emptyFlow()

        override suspend fun connect(products: List<BillingProduct>) = Unit

        override fun purchase(
            activity: Activity,
            productId: String,
        ) = Unit

        override suspend fun restorePurchases(): List<PurchasedItem> = emptyList()

        override fun disconnect() = Unit
    }

    private companion object {
        val PREMIUM_MONTHLY = BillingProduct("premium_monthly", BillingProductType.SUBS)
        val PREMIUM_LIFETIME = BillingProduct("premium_lifetime", BillingProductType.NON_CONSUMABLE)
        val COINS = BillingProduct("coins_pack", BillingProductType.CONSUMABLE)
    }
}

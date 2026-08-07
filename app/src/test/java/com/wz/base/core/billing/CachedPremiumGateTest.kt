package com.wz.base.core.billing

import android.app.Activity
import com.src.billing_library.model.product.BillingProduct
import com.src.billing_library.model.product.BillingProductType
import com.src.billing_library.model.purchase.PurchasedItem
import com.wz.base.core.data.local.datastore.PremiumCacheStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CachedPremiumGateTest {
    private val premiumProductIds = setOf(PREMIUM_MONTHLY.productId, PREMIUM_LIFETIME.productId)

    /**
     * Runs a gate backed by a real [BillingPremiumProvider] whose [BillingRepository] is a fake
     * [StateFlow] of products, so [premium] is driven by [products]: empty → `null`, owned premium
     * product → `true`, otherwise `false`. The provider and the gate share a scope on the test
     * scheduler so [advanceUntilIdle] drives both deterministically.
     */
    private fun runGateTest(
        cached: Boolean?,
        products: MutableStateFlow<List<StoreProduct>>,
        block: suspend TestScope.(CachedPremiumGate, FakePremiumCacheStore, MutableStateFlow<List<StoreProduct>>) -> Unit,
    ) = runTest {
        val scope = CoroutineScope(this.coroutineContext + Job())
        try {
            val provider = BillingPremiumProvider(FakeBillingRepository(products), premiumProductIds, scope)
            val cache = FakePremiumCacheStore(cached)
            val gate = CachedPremiumGate(provider, cache, scope)
            advanceUntilIdle()
            block(gate, cache, products)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun `starts premium when cache is true even without provider result`() =
        runGateTest(cached = true, products = MutableStateFlow(emptyList())) { gate, cache, _ ->
            assertTrue(gate.isPremiumBlocking())
            assertTrue(cache.writes.isEmpty())
        }

    @Test
    fun `starts not premium when cache is null`() =
        runGateTest(cached = null, products = MutableStateFlow(emptyList())) { gate, cache, _ ->
            assertFalse(gate.isPremiumBlocking())
            assertTrue(cache.writes.isEmpty())
        }

    @Test
    fun `provider result true flips gate to premium and writes cache`() =
        runGateTest(cached = null, products = MutableStateFlow(emptyList())) { gate, cache, products ->
            assertFalse(gate.isPremiumBlocking())

            products.value = listOf(StoreProduct(PREMIUM_MONTHLY, detail = null, owned = true))
            advanceUntilIdle()

            assertTrue(gate.isPremiumBlocking())
            assertEquals(listOf(true), cache.writes)
        }

    @Test
    fun `provider null keeps current state and does not write cache`() =
        runGateTest(
            cached = null,
            products = MutableStateFlow(listOf(StoreProduct(PREMIUM_MONTHLY, detail = null, owned = true))),
        ) { gate, cache, products ->
            assertTrue(gate.isPremiumBlocking())
            assertEquals(listOf(true), cache.writes)

            products.value = emptyList()
            advanceUntilIdle()

            assertTrue(gate.isPremiumBlocking())
            assertEquals(listOf(true), cache.writes)
        }

    @Test
    fun `provider false after cached true flips gate and overwrites cache`() =
        runGateTest(
            cached = true,
            products = MutableStateFlow(listOf(StoreProduct(PREMIUM_MONTHLY, detail = null, owned = true))),
        ) { gate, cache, products ->
            assertTrue(gate.isPremiumBlocking())

            products.value = listOf(StoreProduct(COINS, detail = null, owned = true))
            advanceUntilIdle()

            assertFalse(gate.isPremiumBlocking())
            assertEquals(false, cache.writes.last())
            assertEquals(false, cache.read())
        }

    private class FakePremiumCacheStore(
        initial: Boolean?,
    ) : PremiumCacheStore {
        private var stored = initial
        val writes = mutableListOf<Boolean>()

        override suspend fun read(): Boolean? = stored

        override suspend fun write(value: Boolean) {
            stored = value
            writes += value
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

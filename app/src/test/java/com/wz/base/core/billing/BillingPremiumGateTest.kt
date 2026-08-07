package com.wz.base.core.billing

import android.app.Activity
import com.src.billing_library.BillingLibrary
import com.src.billing_library.model.BillingQueryResult
import com.src.billing_library.model.connection.BillingConnectionResult
import com.src.billing_library.model.product.BillingProduct
import com.src.billing_library.model.product.BillingProductType
import com.src.billing_library.model.purchase.PurchaseRecord
import com.src.billing_library.model.purchase.PurchaseUpdate
import com.src.billing_library.model.purchase.PurchasedItem
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BillingPremiumGateTest {
    private val premiumProductIds = setOf(PREMIUM_MONTHLY.productId, PREMIUM_LIFETIME.productId)
    private val catalog = listOf(PREMIUM_MONTHLY, PREMIUM_LIFETIME, COINS)

    @Test
    fun `empty products means not premium`() =
        runTest {
            val gate = BillingPremiumGate(BillingRepositoryImpl(MutableFakeBillingLibrary()), premiumProductIds)

            assertFalse(gate.isPremiumBlocking())
            assertFalse(gate.observePremium().first())
        }

    @Test
    fun `owned premium product means premium`() =
        runTest {
            val fake = MutableFakeBillingLibrary().apply { purchaseRecords = listOf(record(PREMIUM_MONTHLY.productId)) }
            val gate = connectedGate(fake)

            assertTrue(gate.isPremiumBlocking())
            assertTrue(gate.observePremium().first())
        }

    @Test
    fun `owned consumable product is not premium`() =
        runTest {
            val fake = MutableFakeBillingLibrary().apply { purchaseRecords = listOf(record(COINS.productId)) }
            val gate = connectedGate(fake)

            assertFalse(gate.isPremiumBlocking())
            assertFalse(gate.observePremium().first())
        }

    @Test
    fun `consumable owned without owned premium is not premium`() =
        runTest {
            val fake =
                MutableFakeBillingLibrary().apply {
                    purchaseRecords = listOf(record(COINS.productId))
                }
            val gate = connectedGate(fake)

            assertFalse(gate.isPremiumBlocking())
            assertFalse(gate.observePremium().first())
        }

    @Test
    fun `purchase update buying premium flips observePremium to true`() =
        runTest {
            val fake = MutableFakeBillingLibrary()
            val repo = BillingRepositoryImpl(fake)
            repo.connect(catalog)
            val gate = BillingPremiumGate(repo, premiumProductIds)
            assertFalse(gate.observePremium().first())

            fake.listener?.invoke(
                PurchaseUpdate.Succeeded(listOf(PurchasedItem(record(PREMIUM_MONTHLY.productId), null))),
            )

            assertTrue(gate.observePremium().first())
        }

    @Test
    fun `restore bringing back premium means premium`() =
        runTest {
            val fake = MutableFakeBillingLibrary()
            val repo = BillingRepositoryImpl(fake)
            repo.connect(catalog)
            val gate = BillingPremiumGate(repo, premiumProductIds)
            assertFalse(gate.isPremiumBlocking())

            fake.purchaseRecords = listOf(record(PREMIUM_MONTHLY.productId))
            repo.restorePurchases()

            assertTrue(gate.isPremiumBlocking())
            assertTrue(gate.observePremium().first())
        }

    private suspend fun connectedGate(fake: MutableFakeBillingLibrary): BillingPremiumGate {
        val repo = BillingRepositoryImpl(fake)
        repo.connect(catalog)
        return BillingPremiumGate(repo, premiumProductIds)
    }

    private class MutableFakeBillingLibrary : BillingLibrary {
        var purchaseRecords: List<PurchaseRecord> = emptyList()
        var listener: ((PurchaseUpdate) -> Unit)? = null

        override fun setPurchaseUpdateListener(listener: ((PurchaseUpdate) -> Unit)?) {
            this.listener = listener
        }

        override suspend fun connect(): BillingConnectionResult = BillingConnectionResult.Connected

        override suspend fun queryProductDetailsAndPurchases(products: List<BillingProduct>): BillingQueryResult =
            BillingQueryResult(productDetails = emptyList(), purchaseRecords = purchaseRecords)

        override fun purchase(
            activity: Activity,
            productId: String,
        ) = Unit

        override suspend fun restorePurchases(): List<PurchasedItem> = purchaseRecords.map { PurchasedItem(it, null) }

        override fun endConnection() = Unit
    }

    private companion object {
        val PREMIUM_MONTHLY = BillingProduct("premium_monthly", BillingProductType.SUBS)
        val PREMIUM_LIFETIME = BillingProduct("premium_lifetime", BillingProductType.NON_CONSUMABLE)
        val COINS = BillingProduct("coins_pack", BillingProductType.CONSUMABLE)

        fun record(productId: String): PurchaseRecord =
            PurchaseRecord(
                productId = productId,
                purchaseToken = "token-$productId",
                purchaseTime = 0L,
                orderId = "order-$productId",
                isPurchased = true,
                isAcknowledged = true,
            )
    }
}

package com.wz.base.core.billing

import com.src.billing_library.model.connection.BillingConnectionResult
import com.src.billing_library.model.product.BillingProduct
import com.src.billing_library.model.product.BillingProductDetail
import com.src.billing_library.model.product.BillingProductType
import com.src.billing_library.model.purchase.PurchaseUpdate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BillingRepositoryImplTest {
    private val premiumProduct = BillingProduct("premium", BillingProductType.SUBS)

    private fun createRepo(fake: FakeBillingLibrary): BillingRepositoryImpl = BillingRepositoryImpl(fake)

    @Test
    fun `products start empty`() {
        val repo = createRepo(FakeBillingLibrary())
        assertTrue(repo.products.value.isEmpty())
    }

    @Test
    fun `marks owned products from purchase records`() =
        runTest {
            val fake =
                FakeBillingLibrary(
                    purchaseRecords = listOf(purchasedRecord("premium")),
                )
            val repo = createRepo(fake)
            repo.connect(listOf(premiumProduct))
            assertTrue(repo.products.value.single().owned)
        }

    @Test
    fun `purchase delegates to billing library when connected`() =
        runTest {
            val fake = FakeBillingLibrary()
            val repo = createRepo(fake)
            repo.connect(listOf(premiumProduct))
            repo.purchase(android.app.Activity(), "premium")
            assertEquals(listOf("premium"), fake.purchaseCalls)
        }

    @Test
    fun `purchase is ignored when not connected`() =
        runTest {
            val fake = FakeBillingLibrary(connectResult = BillingConnectionResult.Failed)
            val repo = createRepo(fake)
            repo.purchase(android.app.Activity(), "premium")
            assertTrue(fake.purchaseCalls.isEmpty())
        }

    @Test
    fun `succeeded purchase update flips owned flag`() =
        runTest {
            val fake = FakeBillingLibrary()
            val repo = createRepo(fake)
            repo.connect(listOf(premiumProduct))
            assertTrue(repo.products.value.single { it.product.productId == "premium" }.owned.not())

            fake.lastListener?.invoke(
                PurchaseUpdate.Succeeded(
                    listOf(
                        com.src.billing_library.model.purchase
                            .PurchasedItem(purchasedRecord("premium"), null),
                    ),
                ),
            )
            assertTrue(repo.products.value.single { it.product.productId == "premium" }.owned)
        }

    @Test
    fun `restore applies purchases`() =
        runTest {
            val fake =
                FakeBillingLibrary(
                    purchaseRecords = listOf(purchasedRecord("premium")),
                )
            val repo = createRepo(fake)
            repo.connect(listOf(premiumProduct))
            repo.restorePurchases()
            assertTrue(repo.products.value.single().owned)
        }

    @Test
    fun `products expose details and owned flags in config order`() =
        runTest {
            val products = listOf(premiumProduct, oneTimeProduct)
            val fake =
                FakeBillingLibrary(
                    productDetails =
                        listOf(
                            productDetail("premium", name = "Premium"),
                            productDetail("lifetime", name = "Lifetime"),
                        ),
                    purchaseRecords = listOf(purchasedRecord("lifetime")),
                )
            val repo = BillingRepositoryImpl(fake)
            repo.connect(products)

            assertEquals(
                listOf(
                    StoreProduct(premiumProduct, productDetail("premium", name = "Premium"), owned = false),
                    StoreProduct(oneTimeProduct, productDetail("lifetime", name = "Lifetime"), owned = true),
                ),
                repo.products.value,
            )
        }

    @Test
    fun `purchase update flips owned flag and emits success event`() =
        runTest {
            val fake = FakeBillingLibrary()
            val repo = createRepo(fake)
            repo.connect(listOf(premiumProduct))

            fake.lastListener?.invoke(
                PurchaseUpdate.Succeeded(listOf(com.src.billing_library.model.purchase.PurchasedItem(purchasedRecord("premium"), null))),
            )

            assertTrue(repo.products.value.single { it.product.productId == "premium" }.owned)
            assertEquals(PurchaseEvent.Succeeded(listOf("premium")), repo.purchaseEvents.first())
        }

    @Test
    fun `canceled purchase emits cancel event`() =
        runTest {
            val fake = FakeBillingLibrary()
            val repo = createRepo(fake)
            repo.connect(listOf(premiumProduct))

            fake.lastListener?.invoke(PurchaseUpdate.UserCanceled)

            assertEquals(PurchaseEvent.UserCanceled, repo.purchaseEvents.first())
        }

    @Test
    fun `consumable purchase is marked owned`() =
        runTest {
            val consumable = BillingProduct("coins", BillingProductType.CONSUMABLE)
            val fake = FakeBillingLibrary(purchaseRecords = listOf(purchasedRecord("coins")))
            val repo = createRepo(fake)
            repo.connect(listOf(consumable))

            assertTrue(repo.products.value.single { it.product.productId == "coins" }.owned)
        }

    private companion object {
        val oneTimeProduct = BillingProduct("lifetime", BillingProductType.NON_CONSUMABLE)

        fun productDetail(
            productId: String,
            name: String,
        ): BillingProductDetail =
            BillingProductDetail(
                productId = productId,
                name = name,
                productType = "subs",
                description = "desc-$productId",
                oneTimePurchaseOfferDetails = null,
                subscriptionOfferDetails = emptyList(),
            )
    }
}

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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EntitlementRepositoryImplTest {
    private val premiumProduct = BillingProduct("premium", BillingProductType.SUBS)
    private val config = BillingProductConfig(premiumProductIds = setOf("premium"))

    private fun createRepo(fake: FakeBillingLibrary): EntitlementRepositoryImpl = EntitlementRepositoryImpl(fake, config)

    @Test
    fun `starts unknown`() {
        val repo = createRepo(FakeBillingLibrary())
        assertEquals(EntitlementState.Unknown, repo.state.value)
    }

    @Test
    fun `becomes free when no premium purchases`() =
        runTest {
            val fake =
                FakeBillingLibrary(
                    purchaseRecords = listOf(purchasedRecord("other")),
                )
            val repo = createRepo(fake)
            repo.connect(listOf(premiumProduct))
            assertEquals(EntitlementState.Free, repo.state.value)
            assertFalse(repo.isPremiumBlocking())
        }

    @Test
    fun `becomes premium when premium product purchased`() =
        runTest {
            val fake =
                FakeBillingLibrary(
                    purchaseRecords = listOf(purchasedRecord("premium")),
                )
            val repo = createRepo(fake)
            repo.connect(listOf(premiumProduct))
            assertEquals(EntitlementState.Premium, repo.state.value)
            assertTrue(repo.isPremiumBlocking())
        }

    @Test
    fun `stays unknown when connection fails`() =
        runTest {
            val fake = FakeBillingLibrary(connectResult = BillingConnectionResult.Failed)
            val repo = createRepo(fake)
            repo.connect(listOf(premiumProduct))
            assertEquals(EntitlementState.Unknown, repo.state.value)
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
    fun `succeeded purchase update flips to premium`() =
        runTest {
            val fake = FakeBillingLibrary()
            val repo = createRepo(fake)
            repo.connect(listOf(premiumProduct))
            assertEquals(EntitlementState.Free, repo.state.value)

            fake.lastListener?.invoke(
                PurchaseUpdate.Succeeded(
                    listOf(
                        com.src.billing_library.model.purchase
                            .PurchasedItem(purchasedRecord("premium"), null),
                    ),
                ),
            )
            assertEquals(EntitlementState.Premium, repo.state.value)
        }

    @Test
    fun `restore applies purchases`() =
        runTest {
            val fake =
                FakeBillingLibrary(
                    purchaseRecords = listOf(purchasedRecord("premium")),
                )
            val repo = createRepo(fake)
            repo.restorePurchases()
            assertEquals(EntitlementState.Premium, repo.state.value)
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
            val repo = EntitlementRepositoryImpl(fake, configWith(products))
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
    fun `consumable purchase does not grant premium`() =
        runTest {
            val consumable = BillingProduct("coins", BillingProductType.CONSUMABLE)
            val fake = FakeBillingLibrary(purchaseRecords = listOf(purchasedRecord("coins")))
            val repo = createRepo(fake)
            repo.connect(listOf(consumable))

            assertEquals(EntitlementState.Free, repo.state.value)
            assertTrue(repo.products.value.single { it.product.productId == "coins" }.owned)
        }

    private fun configWith(products: List<BillingProduct>): BillingProductConfig =
        BillingProductConfig(
            products = products,
            premiumProductIds = setOf("premium"),
        )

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

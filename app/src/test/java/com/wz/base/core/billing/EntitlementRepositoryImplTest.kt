package com.wz.base.core.billing

import com.src.billing_library.model.connection.BillingConnectionResult
import com.src.billing_library.model.product.BillingProduct
import com.src.billing_library.model.product.BillingProductType
import com.src.billing_library.model.purchase.PurchaseUpdate
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
}

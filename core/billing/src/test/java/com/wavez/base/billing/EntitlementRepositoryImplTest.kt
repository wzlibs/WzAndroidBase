package com.wavez.base.billing

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.src.billing_library.model.BillingQueryResult
import com.src.billing_library.model.connection.BillingConnectionResult
import com.src.billing_library.model.product.BillingProduct
import com.src.billing_library.model.product.BillingProductType
import com.src.billing_library.model.purchase.PurchaseRecord
import com.src.billing_library.model.purchase.PurchaseUpdate
import com.src.billing_library.model.purchase.PurchasedItem
import com.wavez.base.common.DispatcherProvider
import com.wavez.base.common.Logger
import com.wavez.base.datastore.PreferencesStore
import java.io.File
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EntitlementRepositoryImplTest {

    private val fakeBillingLibrary = FakeBillingLibrary()
    private val config = BillingProductConfig(
        premiumProductIds = setOf(PREMIUM_PRODUCT_ID),
        subs = listOf(BillingProduct(PREMIUM_PRODUCT_ID, BillingProductType.SUBS)),
    )

    @Test
    fun `connect delegates to billingLibrary connect and returns its result`() = runTest {
        fakeBillingLibrary.connectResult = BillingConnectionResult.Connected
        val repository = createRepository()

        val result = repository.connect()

        assertEquals(BillingConnectionResult.Connected, result)
        assertEquals(1, fakeBillingLibrary.connectCallCount)
    }

    @Test
    fun `connect with a matching purchased premium record sets state to Premium`() = runTest {
        fakeBillingLibrary.connectResult = BillingConnectionResult.Connected
        fakeBillingLibrary.queryResult = BillingQueryResult(
            productDetails = emptyList(),
            purchaseRecords = listOf(premiumPurchaseRecord()),
        )
        val repository = createRepository()

        repository.connect()

        assertTrue(repository.state.value is EntitlementState.Premium)
    }

    @Test
    fun `connect with no matching purchase record sets state to Free`() = runTest {
        fakeBillingLibrary.connectResult = BillingConnectionResult.Connected
        fakeBillingLibrary.queryResult = BillingQueryResult(
            productDetails = emptyList(),
            purchaseRecords = emptyList(),
        )
        val repository = createRepository()

        repository.connect()

        assertEquals(EntitlementState.Free, repository.state.value)
    }

    @Test
    fun `connect with a mixed purchase record list requiring both conditions sets state to Free`() = runTest {
        fakeBillingLibrary.connectResult = BillingConnectionResult.Connected
        fakeBillingLibrary.queryResult = BillingQueryResult(
            productDetails = emptyList(),
            purchaseRecords = listOf(
                // Matches the premium productId but was never purchased.
                PurchaseRecord(
                    productId = PREMIUM_PRODUCT_ID,
                    purchaseToken = "token-not-purchased",
                    orderId = "order-2",
                    isPurchased = false,
                    isAcknowledged = false,
                ),
                // Purchased, but for a productId that isn't a premium product.
                PurchaseRecord(
                    productId = NON_PREMIUM_PRODUCT_ID,
                    purchaseToken = "token-purchased-non-premium",
                    orderId = "order-3",
                    isPurchased = true,
                    isAcknowledged = true,
                ),
            ),
        )
        val repository = createRepository()

        repository.connect()

        assertEquals(EntitlementState.Free, repository.state.value)
    }

    @Test
    fun `restore updates state the same way connect does`() = runTest {
        fakeBillingLibrary.connectResult = BillingConnectionResult.Connected
        fakeBillingLibrary.queryResult = BillingQueryResult(productDetails = emptyList(), purchaseRecords = emptyList())
        fakeBillingLibrary.restoreResult = listOf(PurchasedItem(premiumPurchaseRecord(), null))
        val repository = createRepository()
        repository.connect()
        assertEquals(EntitlementState.Free, repository.state.value)

        val restored = repository.restore()

        assertEquals(1, restored.size)
        assertTrue(repository.state.value is EntitlementState.Premium)
    }

    @Test
    fun `purchase update from the listener updates state without calling connect again`() = runTest {
        fakeBillingLibrary.connectResult = BillingConnectionResult.Connected
        fakeBillingLibrary.queryResult = BillingQueryResult(productDetails = emptyList(), purchaseRecords = emptyList())
        val repository = createRepository()
        repository.connect()
        assertEquals(EntitlementState.Free, repository.state.value)
        assertEquals(1, fakeBillingLibrary.connectCallCount)

        fakeBillingLibrary.triggerPurchaseUpdate(
            PurchaseUpdate.Succeeded(listOf(PurchasedItem(premiumPurchaseRecord(), null))),
        )
        advanceUntilIdle()

        assertTrue(repository.state.value is EntitlementState.Premium)
        assertEquals(1, fakeBillingLibrary.connectCallCount)
    }

    @Test
    fun `isPremiumBlocking returns true when state is Premium`() = runTest {
        fakeBillingLibrary.connectResult = BillingConnectionResult.Connected
        fakeBillingLibrary.queryResult = BillingQueryResult(
            productDetails = emptyList(),
            purchaseRecords = listOf(premiumPurchaseRecord()),
        )
        val repository = createRepository()

        repository.connect()

        assertTrue(repository.isPremiumBlocking())
    }

    @Test
    fun `isPremiumBlocking returns false when state is Free`() = runTest {
        fakeBillingLibrary.connectResult = BillingConnectionResult.Connected
        fakeBillingLibrary.queryResult = BillingQueryResult(
            productDetails = emptyList(),
            purchaseRecords = emptyList(),
        )
        val repository = createRepository()

        repository.connect()

        assertEquals(false, repository.isPremiumBlocking())
    }

    @Test
    fun `isPremiumBlocking returns false when state is Unknown (before connect)`() = runTest {
        val repository = createRepository()

        assertEquals(false, repository.isPremiumBlocking())
    }

    private fun premiumPurchaseRecord(): PurchaseRecord = PurchaseRecord(
        productId = PREMIUM_PRODUCT_ID,
        purchaseToken = "token",
        orderId = "order-1",
        isPurchased = true,
        isAcknowledged = true,
    )

    /**
     * Builds the repository under test with a real (temp-file-backed) [PreferencesStore] and a
     * [DispatcherProvider] pinned to this test's own [TestScope.testScheduler]. Binding the
     * DataStore's internal actor scope and the repository's internal listener-bridging scope to
     * the *same* virtual scheduler as the test body means a single [advanceUntilIdle] reliably
     * drains everything — including the coroutine launched from the non-suspend purchase-update
     * listener callback — with no real-thread/dispatcher races.
     */
    private fun TestScope.createRepository(): EntitlementRepositoryImpl {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val dataStoreScope = CoroutineScope(dispatcher)
        val dataStore = PreferenceDataStoreFactory.create(
            scope = dataStoreScope,
            produceFile = { File.createTempFile("entitlement-repo-test", ".preferences_pb") },
        )
        val dispatcherProvider = object : DispatcherProvider {
            override val main: CoroutineDispatcher get() = dispatcher
            override val io: CoroutineDispatcher get() = dispatcher
            override val default: CoroutineDispatcher get() = dispatcher
        }
        return EntitlementRepositoryImpl(
            billingLibrary = fakeBillingLibrary,
            config = config,
            preferencesStore = PreferencesStore(dataStore),
            dispatcherProvider = dispatcherProvider,
            logger = NoOpLogger,
        )
    }

    private object NoOpLogger : Logger {
        override fun d(tag: String, message: String) = Unit
        override fun w(tag: String, message: String) = Unit
        override fun e(tag: String, message: String, throwable: Throwable?) = Unit
    }

    private companion object {
        const val PREMIUM_PRODUCT_ID = "premium_sub"
        const val NON_PREMIUM_PRODUCT_ID = "non_premium_sub"
    }
}

package com.wz.base.feature.premium

import android.app.Activity
import com.src.billing_library.model.product.BillingProduct
import com.src.billing_library.model.product.BillingProductType
import com.src.billing_library.model.purchase.PurchaseRecord
import com.src.billing_library.model.purchase.PurchasedItem
import com.wz.base.core.billing.BillingProductConfig
import com.wz.base.core.billing.EntitlementRepository
import com.wz.base.core.billing.EntitlementState
import com.wz.base.core.billing.PurchaseEvent
import com.wz.base.core.billing.StoreProduct
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyBlocking
import org.mockito.kotlin.whenever
import org.mockito.kotlin.wheneverBlocking

@OptIn(ExperimentalCoroutinesApi::class)
class PremiumViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val repository: EntitlementRepository = mock()
    private val config = BillingProductConfig(products = listOf(SUBS), premiumProductIds = setOf(SUBS.productId))

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        whenever(repository.purchaseEvents).thenReturn(emptyFlow())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): PremiumViewModel = PremiumViewModel(repository, config)

    @Test
    fun `connect is called with configured products on init`() =
        runTest(dispatcher) {
            createViewModel()
            advanceUntilIdle()
            verifyBlocking(repository) { connect(config.products) }
        }

    @Test
    fun `exposes products and state from repository`() {
        val product = StoreProduct(SUBS, detail = null, owned = false)
        whenever(repository.products).thenReturn(MutableStateFlow(listOf(product)))
        whenever(repository.state).thenReturn(MutableStateFlow(EntitlementState.Premium))

        val vm = createViewModel()

        assertEquals(listOf(product), vm.products.value)
        assertEquals(EntitlementState.Premium, vm.state.value)
    }

    @Test
    fun `buy delegates to repository`() {
        val vm = createViewModel()
        vm.buy(Activity(), SUBS.productId)
        verify(repository).purchase(any(), eq(SUBS.productId))
    }

    @Test
    fun `restore emits restored message when items found`() =
        runTest(dispatcher) {
            wheneverBlocking { repository.restorePurchases() }.thenReturn(listOf(PurchasedItem(purchasedRecord(), null)))
            val vm = createViewModel()

            val messages = mutableListOf<PremiumMessage>()
            backgroundScope.launch { vm.message.collect { messages.add(it) } }
            advanceUntilIdle()

            vm.restore()
            advanceUntilIdle()

            assertEquals(listOf(PremiumMessage.RestoreSucceeded), messages)
        }

    @Test
    fun `restore emits empty message when nothing restored`() =
        runTest(dispatcher) {
            wheneverBlocking { repository.restorePurchases() }.thenReturn(emptyList())
            val vm = createViewModel()

            val messages = mutableListOf<PremiumMessage>()
            backgroundScope.launch { vm.message.collect { messages.add(it) } }
            advanceUntilIdle()

            vm.restore()
            advanceUntilIdle()

            assertEquals(listOf(PremiumMessage.RestoreEmpty), messages)
        }

    @Test
    fun `purchase events map to messages`() =
        runTest(dispatcher) {
            whenever(repository.purchaseEvents).thenReturn(flowOf(PurchaseEvent.UserCanceled))
            val vm = createViewModel()

            val messages = mutableListOf<PremiumMessage>()
            backgroundScope.launch { vm.message.collect { messages.add(it) } }
            advanceUntilIdle()

            assertEquals(listOf(PremiumMessage.PurchaseCanceled), messages)
        }

    private companion object {
        val SUBS = BillingProduct("premium_monthly", BillingProductType.SUBS)

        fun purchasedRecord(): PurchaseRecord =
            PurchaseRecord(
                productId = SUBS.productId,
                purchaseToken = "token",
                purchaseTime = 0L,
                orderId = "order",
                isPurchased = true,
                isAcknowledged = true,
            )
    }
}

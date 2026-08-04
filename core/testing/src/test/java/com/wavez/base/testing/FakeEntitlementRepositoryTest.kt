package com.wavez.base.testing

import android.app.Activity
import com.src.billing_library.model.connection.BillingConnectionResult
import com.src.billing_library.model.purchase.PurchaseRecord
import com.src.billing_library.model.purchase.PurchasedItem
import com.wavez.base.billing.EntitlementState
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class FakeEntitlementRepositoryTest {

    @Test
    fun `state defaults to Unknown and can be set directly by tests`() {
        val repository = FakeEntitlementRepository()

        assertEquals(EntitlementState.Unknown, repository.state.value)

        repository.state.value = EntitlementState.Premium()

        assertEquals(EntitlementState.Premium(), repository.state.value)
    }

    @Test
    fun `connect returns the configured result and counts calls`() = runTest {
        val repository = FakeEntitlementRepository()
        repository.connectResult = BillingConnectionResult.Failed

        val result = repository.connect()

        assertEquals(BillingConnectionResult.Failed, result)
        assertEquals(1, repository.connectCallCount)
    }

    @Test
    fun `restore returns the configured result and counts calls`() = runTest {
        val repository = FakeEntitlementRepository()
        val purchasedItem = PurchasedItem(
            record = PurchaseRecord(
                productId = "premium_sub",
                purchaseToken = "token",
                orderId = "order-1",
                isPurchased = true,
            ),
            productDetail = null,
        )
        repository.restoreResult = listOf(purchasedItem)

        val restored = repository.restore()

        assertEquals(listOf(purchasedItem), restored)
        assertEquals(1, repository.restoreCallCount)
    }

    @Test
    fun `purchase records the activity and productId it was called with`() {
        val repository = FakeEntitlementRepository()
        val activity = Activity()

        repository.purchase(activity, "premium_sub")

        assertEquals(listOf(activity to "premium_sub"), repository.purchaseCalls)
    }
}

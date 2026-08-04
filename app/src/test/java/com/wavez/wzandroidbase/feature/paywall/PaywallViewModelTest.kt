package com.wavez.wzandroidbase.feature.paywall

import app.cash.turbine.test
import com.src.billing_library.model.product.BillingProduct
import com.src.billing_library.model.product.BillingProductType
import com.wavez.base.billing.BillingProductConfig
import com.wavez.base.billing.EntitlementState
import com.wavez.base.testing.FakeEntitlementRepository
import com.wavez.base.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PaywallViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val config = BillingProductConfig(
        premiumProductIds = setOf("premium_monthly"),
        subs = listOf(BillingProduct("premium_monthly", BillingProductType.SUBS)),
    )

    @Test
    fun `exposes the entitlement state and the first premium product id`() {
        val repository = FakeEntitlementRepository()
        val viewModel = PaywallViewModel(repository, config)

        assertEquals("premium_monthly", viewModel.productId)
        assertEquals(EntitlementState.Unknown, viewModel.state.value)

        repository.state.value = EntitlementState.Premium()

        assertEquals(EntitlementState.Premium(), viewModel.state.value)
    }

    @Test
    fun `purchase emits a PurchaseRequestedEvent with the product id`() = runTest {
        val viewModel = PaywallViewModel(FakeEntitlementRepository(), config)

        viewModel.events.test {
            viewModel.purchase()

            assertEquals(PurchaseRequestedEvent("premium_monthly"), awaitItem())
        }
    }

    @Test
    fun `restore delegates to the repository`() = runTest {
        val repository = FakeEntitlementRepository()
        val viewModel = PaywallViewModel(repository, config)

        viewModel.restore()
        runCurrent()

        assertEquals(1, repository.restoreCallCount)
    }

    @Test
    fun `emits PaywallClosedEvent when the user becomes premium`() = runTest {
        val repository = FakeEntitlementRepository()
        val viewModel = PaywallViewModel(repository, config)

        viewModel.events.test {
            repository.state.value = EntitlementState.Premium()

            assertEquals(PaywallClosedEvent, awaitItem())
        }
    }

    @Test
    fun `does not close while the user is free or unknown`() = runTest {
        val repository = FakeEntitlementRepository()
        val viewModel = PaywallViewModel(repository, config)

        viewModel.events.test {
            repository.state.value = EntitlementState.Free
            repository.state.value = EntitlementState.Unknown

            expectNoEvents()
        }
    }

    @Test
    fun `retries connect when opened while the entitlement is still unknown`() = runTest {
        val repository = FakeEntitlementRepository().apply {
            state.value = EntitlementState.Unknown
        }
        val viewModel = PaywallViewModel(repository, config)
        runCurrent()

        assertEquals(1, repository.connectCallCount)
    }

    @Test
    fun `does not reconnect when the entitlement is already known`() = runTest {
        val repository = FakeEntitlementRepository().apply {
            state.value = EntitlementState.Free
        }
        val viewModel = PaywallViewModel(repository, config)
        runCurrent()

        assertEquals(0, repository.connectCallCount)
    }
}

package com.wz.base.ads

import com.wz.base.common.AllowAllPremiumGate
import com.wz.base.remoteconfig.NoOpRemoteConfig
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Optional

@OptIn(ExperimentalCoroutinesApi::class)
class AdFlowGatewayTest {
    private fun createGateway(): AdFlowGateway =
        AdFlowGateway(
            premiumGate = AllowAllPremiumGate(),
            remoteConfig = Optional.of(NoOpRemoteConfig()),
            scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Default),
        )

    @Test
    fun `serves when remote enabled and not premium`() =
        runTest {
            val gateway = createGateway()
            assertTrue(gateway.shouldServeInternal(remoteEnabled = true, premium = false))
        }

    @Test
    fun `does not serve when premium`() =
        runTest {
            val gateway = createGateway()
            assertFalse(gateway.shouldServeInternal(remoteEnabled = true, premium = true))
        }

    @Test
    fun `does not serve when remote kill-switch off`() =
        runTest {
            val gateway = createGateway()
            assertFalse(gateway.shouldServeInternal(remoteEnabled = false, premium = false))
        }

    @Test
    fun `does not serve when both disabled`() =
        runTest {
            val gateway = createGateway()
            assertFalse(gateway.shouldServeInternal(remoteEnabled = false, premium = true))
        }
}

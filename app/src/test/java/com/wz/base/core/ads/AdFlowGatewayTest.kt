package com.wz.base.core.ads

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Optional

class AdFlowGatewayTest {
    private fun createGateway(gate: AdServeGate?): AdFlowGateway =
        AdFlowGateway(
            serveGate = Optional.ofNullable(gate),
            scope = CoroutineScope(Dispatchers.Default),
        )

    @Test
    fun `serves when no gate bound`() {
        assertTrue(createGateway(null).shouldServe())
    }

    @Test
    fun `serves when gate allows`() {
        assertTrue(createGateway(AdServeGate { true }).shouldServe())
    }

    @Test
    fun `does not serve when gate blocks`() {
        assertFalse(createGateway(AdServeGate { false }).shouldServe())
    }
}

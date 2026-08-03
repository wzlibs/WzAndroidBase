package com.wavez.base.testing

import com.wavez.base.common.NavTarget
import org.junit.Assert.assertEquals
import org.junit.Test

private data class TestTarget(val route: String) : NavTarget

class FakeNavigatorTest {

    @Test
    fun `navigate records targets in order`() {
        val navigator = FakeNavigator()

        navigator.navigate(TestTarget("home"))
        navigator.navigate(TestTarget("detail"))

        assertEquals(listOf(TestTarget("home"), TestTarget("detail")), navigator.navigatedTargets)
    }

    @Test
    fun `back increments call count`() {
        val navigator = FakeNavigator()

        navigator.back()
        navigator.back()

        assertEquals(2, navigator.backCallCount)
    }
}

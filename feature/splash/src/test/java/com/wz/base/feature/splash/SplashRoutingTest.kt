package com.wz.base.feature.splash

import com.wz.base.common.NavTarget
import org.junit.Assert.assertEquals
import org.junit.Test

class SplashRoutingTest {
    @Test
    fun `routes to language selection when not onboarded`() {
        assertEquals(NavTarget.LanguageSelection, resolveStartTarget(onboardingDone = false))
    }

    @Test
    fun `routes to home when onboarded`() {
        assertEquals(NavTarget.Home, resolveStartTarget(onboardingDone = true))
    }
}

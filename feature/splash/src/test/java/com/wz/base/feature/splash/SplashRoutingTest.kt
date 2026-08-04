package com.wz.base.feature.splash

import com.wz.base.common.NavTarget
import org.junit.Assert.assertEquals
import org.junit.Test

class SplashRoutingTest {

    @Test
    fun `routes to onboarding when not onboarded`() {
        assertEquals(NavTarget.Onboarding, resolveStartTarget(onboardingDone = false, authenticated = false))
    }

    @Test
    fun `routes to auth when onboarded but not authenticated`() {
        assertEquals(NavTarget.Auth, resolveStartTarget(onboardingDone = true, authenticated = false))
    }

    @Test
    fun `routes to home when onboarded and authenticated`() {
        assertEquals(NavTarget.Home, resolveStartTarget(onboardingDone = true, authenticated = true))
    }
}

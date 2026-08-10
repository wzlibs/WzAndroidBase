package com.wz.base.core.ads

import android.app.Activity
import com.wz.base.feature.splash.FakeAdGateway
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock

class AppOpenForegroundControllerTest {
    private val activity: Activity = mock()

    @Test
    fun `does not show app open on cold start`() {
        val gateway = FakeAdGateway()
        val controller = AppOpenForegroundController(gateway)

        controller.onProcessStarted()
        controller.onActivityResumed(activity)

        assertEquals(0, gateway.appOpenShowCalls)
    }

    @Test
    fun `shows app open when app resumes after background`() {
        val gateway = FakeAdGateway()
        val controller = AppOpenForegroundController(gateway)

        controller.onProcessStarted()
        controller.onActivityResumed(activity)
        controller.onProcessStopped()
        controller.onProcessStarted()
        controller.onActivityResumed(activity)

        assertEquals(1, gateway.appOpenShowCalls)
    }

    @Test
    fun `does not show app open when activities change in foreground`() {
        val gateway = FakeAdGateway()
        val controller = AppOpenForegroundController(gateway)
        val nextActivity: Activity = mock()

        controller.onProcessStarted()
        controller.onActivityResumed(activity)
        controller.onActivityResumed(nextActivity)

        assertEquals(0, gateway.appOpenShowCalls)
    }

    @Test
    fun `activity lifecycle callback delegates without recursing`() {
        val gateway = FakeAdGateway()
        val controller = AppOpenForegroundController(gateway)

        controller.activityCallbacks.onActivityResumed(activity)

        assertEquals(0, gateway.appOpenShowCalls)
    }

    @Test
    fun `real callback path shows app open after background`() {
        val gateway = FakeAdGateway()
        val controller = AppOpenForegroundController(gateway)

        controller.onProcessStarted()
        controller.activityCallbacks.onActivityResumed(activity)
        controller.onProcessStopped()
        controller.onProcessStarted()
        controller.activityCallbacks.onActivityResumed(activity)

        assertEquals(1, gateway.appOpenShowCalls)
    }
}

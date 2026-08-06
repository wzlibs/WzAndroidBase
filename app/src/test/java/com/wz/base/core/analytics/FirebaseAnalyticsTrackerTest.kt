package com.wz.base.core.analytics

import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentCaptor
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FirebaseAnalyticsTrackerTest {
    @Test
    fun `logScreenView sends screen_view with screen name and class`() {
        val analytics: FirebaseAnalytics = mock()
        val tracker = FirebaseAnalyticsTracker(analytics)

        tracker.logScreenView("home")

        val captor: ArgumentCaptor<Bundle> = ArgumentCaptor.forClass(Bundle::class.java)
        verify(analytics).logEvent(eq(FirebaseAnalytics.Event.SCREEN_VIEW), captor.capture())
        assertEquals("home", captor.value.getString(FirebaseAnalytics.Param.SCREEN_NAME))
        assertEquals("home", captor.value.getString(FirebaseAnalytics.Param.SCREEN_CLASS))
    }

    @Test
    fun `logScreenView throws on blank name`() {
        val tracker = FirebaseAnalyticsTracker(mock<FirebaseAnalytics>())

        assertThrows(IllegalArgumentException::class.java) { tracker.logScreenView(" ") }
    }

    @Test
    fun `setUserId delegates to firebase analytics`() {
        val analytics: FirebaseAnalytics = mock()
        val tracker = FirebaseAnalyticsTracker(analytics)

        tracker.setUserId("user-1")

        verify(analytics).setUserId("user-1")
    }

    @Test
    fun `logEvent with AnalyticsEvent delegates to name and params`() {
        val analytics: FirebaseAnalytics = mock()
        val tracker = FirebaseAnalyticsTracker(analytics)

        tracker.logEvent(AnalyticsEvent("button_click", mapOf("item_id" to "settings")))

        val captor: ArgumentCaptor<Bundle> = ArgumentCaptor.forClass(Bundle::class.java)
        verify(analytics).logEvent(eq("button_click"), captor.capture())
        assertEquals("settings", captor.value.getString("item_id"))
    }
}

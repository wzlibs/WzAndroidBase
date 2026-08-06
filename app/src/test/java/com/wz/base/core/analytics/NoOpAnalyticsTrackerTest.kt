package com.wz.base.core.analytics

import org.junit.Test

class NoOpAnalyticsTrackerTest {
    @Test
    fun `logEvent is callable`() {
        val tracker = NoOpAnalyticsTracker()
        tracker.logEvent("event", mapOf("k" to "v"))
        tracker.logEvent(AnalyticsEvent("event", mapOf("k" to "v")))
        tracker.setUserId("user-1")
        tracker.logScreenView("Home")
    }
}

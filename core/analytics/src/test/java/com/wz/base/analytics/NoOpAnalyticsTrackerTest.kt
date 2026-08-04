package com.wz.base.analytics

import org.junit.Test

class NoOpAnalyticsTrackerTest {
    @Test
    fun `logEvent is callable`() {
        val tracker = NoOpAnalyticsTracker()
        tracker.logEvent("event", mapOf("k" to "v"))
        tracker.setUserId("user-1")
        tracker.logScreenView("Home")
    }
}

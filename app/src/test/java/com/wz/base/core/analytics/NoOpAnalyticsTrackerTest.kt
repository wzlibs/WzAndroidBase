package com.wz.base.core.analytics

import org.junit.Test

class NoOpAnalyticsTrackerTest {
    @Test
    fun `methods are callable without throwing`() {
        val tracker = NoOpAnalyticsTracker()
        tracker.setUserId("user-1")
        tracker.logScreenView("Home")
    }
}

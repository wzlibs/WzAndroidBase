package com.wavez.base.analytics

import org.junit.Test

class NoOpAnalyticsTrackerTest {

    @Test
    fun `trackEvent records nothing and never throws`() {
        val tracker = NoOpAnalyticsTracker()

        tracker.trackEvent("screen_view")
        tracker.trackEvent("purchase", mapOf("product_id" to "premium", "value" to 5))
        tracker.trackEvent("event", emptyMap())
    }
}

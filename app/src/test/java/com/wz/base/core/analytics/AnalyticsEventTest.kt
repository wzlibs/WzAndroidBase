package com.wz.base.core.analytics

import org.junit.Assert.assertEquals
import org.junit.Test

class AnalyticsEventTest {
    @Test
    fun `stores name and params`() {
        val event = AnalyticsEvent("button_click", mapOf("item_id" to "settings"))

        assertEquals("button_click", event.name)
        assertEquals(mapOf<String, Any?>("item_id" to "settings"), event.params)
    }

    @Test
    fun `params default to empty`() {
        assertEquals(emptyMap<String, Any?>(), AnalyticsEvent("screen_view").params)
    }
}

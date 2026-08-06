package com.wz.base.core.analytics.screen

import com.wz.base.core.analytics.AnalyticsTracker
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

class AnalyticsNavigationLoggerTest {
    private val tracker: AnalyticsTracker = mock()

    @Test
    fun `logs on first navigation to a screen`() {
        val logger = AnalyticsNavigationLogger(tracker)

        logger.onNavigated(screen("home"))

        verify(tracker).logScreenView("home")
    }

    @Test
    fun `does not log the same screen twice in a row`() {
        val logger = AnalyticsNavigationLogger(tracker)

        logger.onNavigated(screen("home"))
        logger.onNavigated(screen("home"))

        verify(tracker).logScreenView("home")
    }

    @Test
    fun `logs again after navigating to a different screen`() {
        val logger = AnalyticsNavigationLogger(tracker)

        logger.onNavigated(screen("home"))
        logger.onNavigated(screen("settings"))

        verify(tracker).logScreenView("home")
        verify(tracker).logScreenView("settings")
    }

    private fun screen(name: String): AnalyticsScreen =
        object : AnalyticsScreen {
            override val analyticsScreenName: String = name
        }
}

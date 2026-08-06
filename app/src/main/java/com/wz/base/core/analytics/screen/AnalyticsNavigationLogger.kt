package com.wz.base.core.analytics.screen

import com.wz.base.core.analytics.AnalyticsTracker
import javax.inject.Inject

/**
 * Logs a screen-view only when the navigation layer confirms a new destination. Consecutive
 * navigations to the same screen are deduplicated. Never driven by lifecycle callbacks.
 */
class AnalyticsNavigationLogger
    @Inject
    constructor(
        private val analyticsTracker: AnalyticsTracker,
    ) {
        private var lastLoggedScreen: String? = null

        fun onNavigated(screen: AnalyticsScreen) {
            val name = screen.analyticsScreenName
            if (name == lastLoggedScreen) return
            lastLoggedScreen = name
            analyticsTracker.logScreenView(name)
        }
    }

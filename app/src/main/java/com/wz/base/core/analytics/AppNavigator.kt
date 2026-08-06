package com.wz.base.core.analytics

import android.content.Context
import android.content.Intent
import com.wz.base.core.analytics.screen.AnalyticsNavigationLogger
import com.wz.base.core.analytics.screen.AnalyticsScreen
import javax.inject.Inject

/**
 * Replaces raw `startActivity` calls in features. Starts [intent] and, once navigation is confirmed,
 * asks [AnalyticsNavigationLogger] to log the destination [screen].
 */
class AppNavigator
    @Inject
    constructor(
        private val navigationLogger: AnalyticsNavigationLogger,
    ) {
        fun navigate(
            context: Context,
            screen: AnalyticsScreen,
            intent: Intent,
        ) {
            context.startActivity(intent)
            navigationLogger.onNavigated(screen)
        }
    }

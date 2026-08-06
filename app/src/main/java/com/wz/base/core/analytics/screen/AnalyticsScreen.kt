package com.wz.base.core.analytics.screen

/**
 * A screen that can be tracked. [analyticsScreenName] must be a hardcoded, stable string — never
 * derived from a class name, and never renamed once Firebase is linked to BigQuery.
 */
interface AnalyticsScreen {
    val analyticsScreenName: String
}

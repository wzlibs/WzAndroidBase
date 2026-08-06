package com.wz.base.core.analytics

/**
 * Analytics seam. The app provides a real implementation (e.g. Firebase Analytics) by binding
 * `@Binds AnalyticsTracker`; when absent, [NoOpAnalyticsTracker] drops all events.
 */
interface AnalyticsTracker {
    fun logEvent(
        name: String,
        params: Map<String, Any?> = emptyMap(),
    )

    fun setUserId(userId: String?)

    fun logScreenView(screenName: String)
}

/**
 * No-op default: records nothing. Used when no real analytics is bound.
 */
class NoOpAnalyticsTracker : AnalyticsTracker {
    override fun logEvent(
        name: String,
        params: Map<String, Any?>,
    ) = Unit

    override fun setUserId(userId: String?) = Unit

    override fun logScreenView(screenName: String) = Unit
}

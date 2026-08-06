package com.wz.base.core.analytics

/**
 * Analytics seam. Hilt binds [FirebaseAnalyticsTracker] as the runtime implementation;
 * [NoOpAnalyticsTracker] drops all events and is used in unit tests and standalone builds.
 */
interface AnalyticsTracker {
    fun setUserId(userId: String?)

    /**
     * Logs a screen-view for a stable screen name. Callers must pass a non-blank name;
     * implementations may `require(screenName.isNotBlank())` to fail fast.
     */
    fun logScreenView(screenName: String)
}

/**
 * No-op default: records nothing. Used when no real analytics is bound (tests, standalone builds).
 */
class NoOpAnalyticsTracker : AnalyticsTracker {
    override fun setUserId(userId: String?) = Unit

    override fun logScreenView(screenName: String) = Unit
}

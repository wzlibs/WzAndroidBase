package com.wavez.base.analytics

/**
 * Vendor-neutral analytics seam. Base ships [NoOpAnalyticsTracker]; an app that wants real
 * analytics provides its own implementation (Firebase Analytics, Adjust, Amplitude...) through the
 * optional Hilt binding in `di/AnalyticsModule`.
 */
interface AnalyticsTracker {

    fun trackEvent(name: String, params: Map<String, Any?> = emptyMap())
}

/** Default: records nothing. */
class NoOpAnalyticsTracker : AnalyticsTracker {
    override fun trackEvent(name: String, params: Map<String, Any?>) = Unit
}

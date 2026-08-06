package com.wz.base.core.analytics

/**
 * Stable event names, in `snake_case`. These map to the `event_name` column in BigQuery once
 * Firebase Analytics is linked — **never rename** them after production rollout.
 */
object AnalyticsEventNames {
    const val SCREEN_VIEW = "screen_view"
    const val BUTTON_CLICK = "button_click"
    const val NAVIGATION = "navigation"
    const val SETTINGS_ROW_CLICK = "settings_row_click"
    const val SETTINGS_CHANGE = "settings_change"
    const val ONBOARDING_PAGE_VIEW = "onboarding_page_view"
    const val ONBOARDING_NEXT = "onboarding_next"
    const val ONBOARDING_SKIP = "onboarding_skip"
    const val ONBOARDING_COMPLETE = "onboarding_complete"
    const val LANGUAGE_SELECTED = "language_selected"
    const val UPDATE_CHECK = "update_check"
    const val RATE_PROMPT = "rate_prompt"
    const val EXTERNAL_LINK_OPEN = "external_link_open"
    const val AD_REQUESTED = "ad_requested"
    const val AD_CLOSED = "ad_closed"
    const val CONSENT_RESOLVED = "consent_resolved"
}

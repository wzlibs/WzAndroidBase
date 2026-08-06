package com.wz.base.core.analytics

/**
 * A single analytics event before it is dispatched. Immutable; [name] should come from
 * [AnalyticsEventNames] and param keys from [AnalyticsParam].
 */
data class AnalyticsEvent(
    val name: String,
    val params: Map<String, Any?> = emptyMap(),
)

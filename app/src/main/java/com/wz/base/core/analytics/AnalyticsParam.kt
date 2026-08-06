package com.wz.base.core.analytics

/**
 * Stable param names, in `snake_case`. These become BigQuery column names once Firebase Analytics
 * is linked to BigQuery — **never rename** them after production rollout, or historical queries
 * break.
 */
object AnalyticsParam {
    const val SCREEN_NAME = "screen_name"
    const val SCREEN_CLASS = "screen_class"
    const val ACTION = "action"
    const val SOURCE = "source"
    const val TARGET = "target"
    const val RESULT = "result"
    const val ITEM_ID = "item_id"
    const val ITEM_NAME = "item_name"
    const val VALUE = "value"
    const val ERROR_CODE = "error_code"
    const val DURATION_MS = "duration_ms"
    const val PLACEMENT_ID = "placement_id"
    const val PAGE_INDEX = "page_index"
    const val LANGUAGE_CODE = "language_code"
    const val THEME_MODE = "theme_mode"
    const val LOCALE_TAG = "locale_tag"
}

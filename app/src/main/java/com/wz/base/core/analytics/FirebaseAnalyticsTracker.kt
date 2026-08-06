package com.wz.base.core.analytics

import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Production [AnalyticsTracker] backed by Firebase Analytics. Event dispatch is fire-and-forget —
 * the Firebase SDK silently swallows failures. The [FirebaseAnalytics] instance is provided by
 * [com.wz.base.core.analytics.di.AnalyticsModule] via `FirebaseAnalytics.getInstance(context)`.
 * See [toBundle] for the param type conversion rules.
 */
@Singleton
class FirebaseAnalyticsTracker
    @Inject
    constructor(
        private val firebaseAnalytics: FirebaseAnalytics,
    ) : AnalyticsTracker {
        override fun logEvent(
            name: String,
            params: Map<String, Any?>,
        ) {
            firebaseAnalytics.logEvent(name, toBundle(params))
        }

        override fun logEvent(event: AnalyticsEvent) = logEvent(event.name, event.params)

        override fun setUserId(userId: String?) {
            firebaseAnalytics.setUserId(userId)
        }

        override fun logScreenView(screenName: String) {
            require(screenName.isNotBlank()) { "screenName must not be blank" }
            logEvent(
                FirebaseAnalytics.Event.SCREEN_VIEW,
                mapOf(
                    FirebaseAnalytics.Param.SCREEN_NAME to screenName,
                    FirebaseAnalytics.Param.SCREEN_CLASS to screenName,
                ),
            )
        }
    }

/**
 * Converts analytics params into a [Bundle], widening numeric types and dropping `null`/unsupported
 * values without throwing (an event is never suppressed because of a bad param value). Booleans are
 * stored as `1L` / `0L`.
 */
internal fun toBundle(params: Map<String, Any?>): Bundle {
    val bundle = Bundle()
    params.forEach { (key, value) ->
        when (value) {
            is String -> bundle.putString(key, value)
            is Int -> bundle.putLong(key, value.toLong())
            is Long -> bundle.putLong(key, value)
            is Float -> bundle.putDouble(key, value.toDouble())
            is Double -> bundle.putDouble(key, value)
            is Boolean -> bundle.putLong(key, if (value) 1L else 0L)
            else -> Unit
        }
    }
    return bundle
}

package com.wavez.wzandroidbase

/** App-facing links used by the rate/share/feedback actions (values are per-app, configured in DI). */
data class AppLinks(
    val playStoreUrl: String,
    val feedbackEmail: String,
)

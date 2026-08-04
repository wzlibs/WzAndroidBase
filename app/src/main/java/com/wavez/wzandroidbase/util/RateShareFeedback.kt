package com.wavez.wzandroidbase.util

import android.content.Intent
import android.net.Uri

/** Intent builders for the common rate / share / feedback actions. */
object RateShareFeedback {

    fun rateIntent(url: String): Intent =
        Intent(Intent.ACTION_VIEW, Uri.parse(url))

    fun shareTextIntent(message: String): Intent =
        Intent.createChooser(
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            },
            null,
        )

    fun feedbackIntent(email: String): Intent =
        Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email"))
}

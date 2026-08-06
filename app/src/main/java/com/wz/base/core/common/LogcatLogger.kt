package com.wz.base.core.common

import android.util.Log

/**
 * [Logger] backed by Android [Log]. `TAG` is truncated to 23 chars (Logcat limit).
 */
class LogcatLogger : Logger {
    private companion object {
        const val MAX_TAG_LENGTH = 23
    }

    override fun v(
        tag: String,
        message: String,
    ) {
        Log.v(tag.tag(), message)
    }

    override fun d(
        tag: String,
        message: String,
    ) {
        Log.d(tag.tag(), message)
    }

    override fun i(
        tag: String,
        message: String,
    ) {
        Log.i(tag.tag(), message)
    }

    override fun w(
        tag: String,
        message: String,
        throwable: Throwable?,
    ) {
        if (throwable != null) {
            Log.w(tag.tag(), message, throwable)
        } else {
            Log.w(tag.tag(), message)
        }
    }

    override fun e(
        tag: String,
        message: String,
        throwable: Throwable?,
    ) {
        if (throwable != null) {
            Log.e(tag.tag(), message, throwable)
        } else {
            Log.e(tag.tag(), message)
        }
    }

    private fun String.tag(): String = if (length > MAX_TAG_LENGTH) substring(0, MAX_TAG_LENGTH) else this
}

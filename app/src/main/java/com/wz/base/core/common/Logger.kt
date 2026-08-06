package com.wz.base.core.common

/**
 * Minimal logging abstraction. Production uses [LogcatLogger]; tests can inject a no-op.
 */
interface Logger {
    fun v(
        tag: String,
        message: String,
    )

    fun d(
        tag: String,
        message: String,
    )

    fun i(
        tag: String,
        message: String,
    )

    fun w(
        tag: String,
        message: String,
        throwable: Throwable? = null,
    )

    fun e(
        tag: String,
        message: String,
        throwable: Throwable? = null,
    )
}

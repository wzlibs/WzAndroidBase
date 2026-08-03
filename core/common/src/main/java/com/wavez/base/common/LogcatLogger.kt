package com.wavez.base.common

import android.util.Log

open class LogcatLogger(private val debugEnabled: Boolean) : Logger {

    internal enum class Level { DEBUG, WARN, ERROR }

    override fun d(tag: String, message: String) {
        if (debugEnabled) writeLog(Level.DEBUG, tag, message, null)
    }

    override fun w(tag: String, message: String) {
        if (debugEnabled) writeLog(Level.WARN, tag, message, null)
    }

    override fun e(tag: String, message: String, throwable: Throwable?) {
        if (debugEnabled) writeLog(Level.ERROR, tag, message, throwable)
    }

    internal open fun writeLog(level: Level, tag: String, message: String, throwable: Throwable?) {
        when (level) {
            Level.DEBUG -> Log.d(tag, message)
            Level.WARN -> Log.w(tag, message)
            Level.ERROR -> Log.e(tag, message, throwable)
        }
    }
}

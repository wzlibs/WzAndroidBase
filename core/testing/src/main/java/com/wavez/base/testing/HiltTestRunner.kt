package com.wavez.base.testing

import android.app.Application
import android.content.Context
import androidx.test.runner.AndroidJUnitRunner
import dagger.hilt.android.testing.HiltTestApplication

/**
 * Base instrumentation runner for Hilt tests: installs [HiltTestApplication] (which wires the
 * test Hilt components) instead of the app's real [Application]. Point a module's
 * `testInstrumentationRunner` at this class and annotate tests with `@HiltAndroidTest`.
 */
class HiltTestRunner : AndroidJUnitRunner() {

    override fun newApplication(cl: ClassLoader?, className: String?, context: Context?): Application =
        super.newApplication(cl, HiltTestApplication::class.java.name, context)
}

package com.wavez.base.ui

import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
import com.wavez.base.common.LocaleProvider

/**
 * Opt-in delegate that applies the [LocaleProvider]'s current locale to a [Context] before the
 * view tree is built. Screens opt in by wrapping the base context in [attachBaseContext]; the
 * [LocaleProvider] is typically resolved through a Hilt `@EntryPoint` because Hilt field injection
 * is not available that early in the activity lifecycle.
 */
class LocaleDelegate(private val localeProvider: LocaleProvider) {

    fun attachBaseContext(base: Context): Context {
        val config = Configuration(base.resources.configuration).apply {
            setLocales(LocaleList(localeProvider.currentLocale()))
        }
        return base.createConfigurationContext(config)
    }
}

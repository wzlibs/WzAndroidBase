package com.wavez.wzandroidbase.ui

import android.content.Context
import androidx.activity.ComponentActivity
import com.wavez.base.ui.LocaleDelegate
import com.wavez.wzandroidbase.di.LocaleProviderEntryPoint
import dagger.hilt.android.EntryPointAccessors

/**
 * Compose activity base that applies the app's configured locale before the view tree is built.
 * Hilt field injection is not available in [attachBaseContext], so the [LocaleProvider] is
 * resolved synchronously through [LocaleProviderEntryPoint] (the spec's `@EntryPoint` pattern).
 */
abstract class LocaleAwareComponentActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        val localeProvider = EntryPointAccessors.fromApplication(
            newBase.applicationContext,
            LocaleProviderEntryPoint::class.java,
        ).localeProvider()
        super.attachBaseContext(LocaleDelegate(localeProvider).attachBaseContext(newBase))
    }
}

package com.wavez.base.common

import java.util.Locale

fun interface LocaleProvider {
    fun currentLocale(): Locale
}

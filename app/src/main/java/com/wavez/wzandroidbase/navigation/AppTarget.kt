package com.wavez.wzandroidbase.navigation

import com.wavez.base.common.NavTarget

/** Destinations of the base app. ViewModels emit these via navigation [com.wavez.base.common.UiEvent]s. */
enum class AppTarget : NavTarget {
    Home,
    Settings,
    Onboarding,
    Paywall,
    ViewShowcase,
    ComposeShowcase,
}

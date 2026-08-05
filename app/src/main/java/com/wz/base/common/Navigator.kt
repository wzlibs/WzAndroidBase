package com.wz.base.common

/**
 * Navigation targets the app can route to. Implemented in `:app` via a [Navigator].
 */
sealed interface NavTarget {
    /** First-launch language selection, shown before onboarding. */
    data object LanguageSelection : NavTarget

    /** First-launch onboarding. */
    data object Onboarding : NavTarget

    /** Main screen (BottomNav with tabs + settings entry). */
    data object Home : NavTarget

    /** Settings screen. */
    data object Settings : NavTarget
}

/**
 * Abstraction over screen navigation so feature modules don't depend on `:app`.
 * The app provides a real implementation that launches Activities.
 */
interface Navigator {
    fun navigate(target: NavTarget)
}

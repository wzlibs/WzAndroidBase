package com.wz.base.feature.home

import androidx.lifecycle.ViewModel
import com.wz.base.common.NavTarget
import com.wz.base.common.Navigator
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * Manages the main screen: placeholder tabs + settings entry.
 */
@HiltViewModel
class HomeViewModel
    @Inject
    constructor(
        private val navigator: Navigator,
    ) : ViewModel() {
        fun openSettings() {
            navigator.navigate(NavTarget.Settings)
        }
    }

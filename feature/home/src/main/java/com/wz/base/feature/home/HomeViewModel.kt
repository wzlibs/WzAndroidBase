package com.wz.base.feature.home

import androidx.lifecycle.viewModelScope
import com.wz.base.common.NavTarget
import com.wz.base.common.Navigator
import com.wz.base.datastore.AuthPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Manages the main screen: placeholder tabs + logout (clears session and routes to Auth).
 */
@HiltViewModel
class HomeViewModel
    @Inject
    constructor(
        private val authPreferences: AuthPreferences,
        private val navigator: Navigator,
    ) : androidx.lifecycle.ViewModel() {
        fun openSettings() {
            navigator.navigate(NavTarget.Settings)
        }

        fun logout() {
            viewModelScope.launch {
                authPreferences.clearSession()
                navigator.navigate(NavTarget.Auth)
            }
        }
    }

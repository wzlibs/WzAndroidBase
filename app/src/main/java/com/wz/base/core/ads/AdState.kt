package com.wz.base.core.ads

sealed interface AdState {
    data object Idle : AdState

    data object Loading : AdState

    data object Loaded : AdState

    data object Failed : AdState

    data object Showing : AdState
}

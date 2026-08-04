package com.wavez.wzandroidbase.feature.showcase

import androidx.lifecycle.ViewModel
import com.wavez.base.common.BaseViewModel
import com.wavez.base.common.UiEvent
import com.wavez.wzandroidbase.navigation.AppTarget
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class NavigateShowcaseEvent(val target: AppTarget) : UiEvent

@HiltViewModel
class ShowcaseViewModel @Inject constructor(repository: ShowcaseRepository) : BaseViewModel() {
    private val _state = MutableStateFlow(repository.load())
    val state: StateFlow<ShowcaseUiState> = _state

    fun openView() = sendEvent(NavigateShowcaseEvent(AppTarget.ViewShowcase))

    fun openCompose() = sendEvent(NavigateShowcaseEvent(AppTarget.ComposeShowcase))
}

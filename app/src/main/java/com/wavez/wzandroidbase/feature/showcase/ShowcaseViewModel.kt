package com.wavez.wzandroidbase.feature.showcase

import androidx.lifecycle.ViewModel
import com.wavez.base.common.BaseViewModel
import com.wavez.base.common.UiEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class NavigateShowcaseEvent(val target: ShowcaseTarget) : UiEvent

@HiltViewModel
class ShowcaseViewModel @Inject constructor(repository: ShowcaseRepository) : BaseViewModel() {
    private val _state = MutableStateFlow(repository.load())
    val state: StateFlow<ShowcaseUiState> = _state

    fun openView() = sendEvent(NavigateShowcaseEvent(ShowcaseTarget.View))

    fun openCompose() = sendEvent(NavigateShowcaseEvent(ShowcaseTarget.Compose))
}

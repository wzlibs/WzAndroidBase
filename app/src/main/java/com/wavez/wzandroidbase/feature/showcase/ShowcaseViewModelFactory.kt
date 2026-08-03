package com.wavez.wzandroidbase.feature.showcase

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class ShowcaseViewModelFactory(
    private val repository: ShowcaseRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        check(modelClass.isAssignableFrom(ShowcaseViewModel::class.java))
        return ShowcaseViewModel(repository) as T
    }
}

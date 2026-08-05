package com.wz.base.feature.home

import com.wz.base.common.NavTarget
import com.wz.base.common.Navigator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val navigator: Navigator = mock()

    private fun createViewModel(): HomeViewModel = HomeViewModel(navigator)

    @Test
    fun `openSettings navigates to settings`() {
        createViewModel().openSettings()
        verify(navigator).navigate(NavTarget.Settings)
    }
}

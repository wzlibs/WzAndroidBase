package com.wz.base.feature.home

import com.wz.base.common.NavTarget
import com.wz.base.common.Navigator
import com.wz.base.datastore.AuthPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val authPreferences: AuthPreferences = mock()
    private val navigator: Navigator = mock()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): HomeViewModel = HomeViewModel(authPreferences, navigator)

    @Test
    fun `openSettings navigates to settings`() {
        createViewModel().openSettings()
        verify(navigator).navigate(NavTarget.Settings)
    }

    @Test
    fun `logout clears session and navigates to auth`() =
        runTest {
            createViewModel().logout()
            dispatcher.scheduler.advanceUntilIdle()
            verify(authPreferences).clearSession()
            verify(navigator).navigate(NavTarget.Auth)
        }
}

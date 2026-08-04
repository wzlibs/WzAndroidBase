package com.wz.base.feature.settings

import com.wz.base.common.NavTarget
import com.wz.base.common.Navigator
import com.wz.base.datastore.AuthPreferences
import com.wz.base.datastore.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.util.Optional

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val settingsRepository: SettingsRepository = mock()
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

    private fun createViewModel(): SettingsViewModel {
        whenever(settingsRepository.themeMode).thenReturn(
            kotlinx.coroutines.flow.flowOf(SettingsRepository.THEME_SYSTEM),
        )
        whenever(settingsRepository.localeTag).thenReturn(
            kotlinx.coroutines.flow.flowOf(SettingsRepository.LOCALE_SYSTEM),
        )
        return SettingsViewModel(settingsRepository, authPreferences, navigator, Optional.empty())
    }

    @Test
    fun `starts with system theme`() {
        assertEquals(SettingsRepository.THEME_SYSTEM, createViewModel().themeMode.value)
    }

    @Test
    fun `setThemeMode persists to repository`() =
        runTest {
            createViewModel().setThemeMode(SettingsRepository.THEME_DARK)
            dispatcher.scheduler.advanceUntilIdle()
            verify(settingsRepository).setThemeMode(SettingsRepository.THEME_DARK)
        }

    @Test
    fun `setLocaleTag persists to repository`() =
        runTest {
            createViewModel().setLocaleTag(SettingsRepository.LOCALE_VI)
            dispatcher.scheduler.advanceUntilIdle()
            verify(settingsRepository).setLocaleTag(SettingsRepository.LOCALE_VI)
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

package com.wavez.wzandroidbase.feature.home

import app.cash.turbine.test
import com.wavez.base.testing.MainDispatcherRule
import com.wavez.wzandroidbase.feature.settings.SettingsRepository
import com.wavez.wzandroidbase.feature.settings.ThemeMode
import com.wavez.wzandroidbase.navigation.AppTarget
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `first launch routes to onboarding`() = runTest {
        val repository = FakeSettingsRepository(onboardingSeen = false)
        val viewModel = HomeViewModel(repository)

        viewModel.events.test {
            advanceUntilIdle()

            assertEquals(NavigateHomeEvent(AppTarget.Onboarding), awaitItem())
        }
    }

    @Test
    fun `returning user is not re-routed to onboarding`() = runTest {
        val repository = FakeSettingsRepository(onboardingSeen = true)
        val viewModel = HomeViewModel(repository)

        viewModel.events.test {
            advanceUntilIdle()

            expectNoEvents()
        }
    }

    @Test
    fun `openSettings emits the Settings target`() = runTest {
        val viewModel = HomeViewModel(FakeSettingsRepository(onboardingSeen = true))

        viewModel.events.test {
            viewModel.openSettings()

            assertEquals(NavigateHomeEvent(AppTarget.Settings), awaitItem())
        }
    }

    @Test
    fun `openPaywall emits the Paywall target`() = runTest {
        val viewModel = HomeViewModel(FakeSettingsRepository(onboardingSeen = true))

        viewModel.events.test {
            viewModel.openPaywall()

            assertEquals(NavigateHomeEvent(AppTarget.Paywall), awaitItem())
        }
    }

    @Test
    fun `openComposeShowcase emits the Compose showcase target`() = runTest {
        val viewModel = HomeViewModel(FakeSettingsRepository(onboardingSeen = true))

        viewModel.events.test {
            viewModel.openComposeShowcase()

            assertEquals(NavigateHomeEvent(AppTarget.ComposeShowcase), awaitItem())
        }
    }

    private class FakeSettingsRepository(onboardingSeen: Boolean) : SettingsRepository {
        override val themeMode = MutableStateFlow(ThemeMode.System)
        override val localeTag = MutableStateFlow<String?>(null)
        override val onboardingSeen = MutableStateFlow(onboardingSeen)

        override suspend fun awaitLoaded() = Unit

        override suspend fun isOnboardingSeen(): Boolean = onboardingSeen.value

        override suspend fun setThemeMode(mode: ThemeMode) = Unit
        override suspend fun setLocale(tag: String?) = Unit
        override suspend fun setOnboardingSeen() {
            onboardingSeen.value = true
        }
    }
}

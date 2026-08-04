package com.wavez.wzandroidbase.feature.settings

import app.cash.turbine.test
import com.wavez.base.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `exposes the repository theme and locale state`() {
        val repository = FakeSettingsRepository().apply {
            themeModeFlow.value = ThemeMode.Dark
            localeTagFlow.value = "vi"
        }
        val viewModel = SettingsViewModel(repository)

        assertEquals(ThemeMode.Dark, viewModel.themeMode.value)
        assertEquals("vi", viewModel.localeTag.value)
    }

    @Test
    fun `selectThemeMode persists the choice`() = runTest {
        val repository = FakeSettingsRepository()
        val viewModel = SettingsViewModel(repository)

        viewModel.selectThemeMode(ThemeMode.Dark)
        advanceUntilIdle()

        assertEquals(ThemeMode.Dark, repository.setThemeModes.single())
    }

    @Test
    fun `selectLocale persists the tag including null`() = runTest {
        val repository = FakeSettingsRepository()
        val viewModel = SettingsViewModel(repository)

        viewModel.selectLocale("vi")
        advanceUntilIdle()
        viewModel.selectLocale(null)
        advanceUntilIdle()

        assertEquals(listOf("vi", null), repository.setLocaleTags)
    }

    @Test
    fun `openRate emits RateAppEvent`() = runTest {
        val viewModel = SettingsViewModel(FakeSettingsRepository())

        viewModel.events.test {
            viewModel.openRate()
            assertEquals(RateAppEvent, awaitItem())
        }
    }

    @Test
    fun `openShare emits ShareAppEvent`() = runTest {
        val viewModel = SettingsViewModel(FakeSettingsRepository())

        viewModel.events.test {
            viewModel.openShare()
            assertEquals(ShareAppEvent, awaitItem())
        }
    }

    @Test
    fun `openFeedback emits FeedbackAppEvent`() = runTest {
        val viewModel = SettingsViewModel(FakeSettingsRepository())

        viewModel.events.test {
            viewModel.openFeedback()
            assertEquals(FeedbackAppEvent, awaitItem())
        }
    }

    private class FakeSettingsRepository : SettingsRepository {
        val themeModeFlow = MutableStateFlow(ThemeMode.System)
        val localeTagFlow = MutableStateFlow<String?>(null)
        val onboardingSeenFlow = MutableStateFlow(false)

        val setThemeModes = mutableListOf<ThemeMode>()
        val setLocaleTags = mutableListOf<String?>()

        override val themeMode = themeModeFlow
        override val localeTag = localeTagFlow
        override val onboardingSeen = onboardingSeenFlow

        override suspend fun awaitLoaded() = Unit

        override suspend fun isOnboardingSeen(): Boolean = onboardingSeenFlow.value

        override suspend fun setThemeMode(mode: ThemeMode) {
            themeModeFlow.value = mode
            setThemeModes += mode
        }

        override suspend fun setLocale(tag: String?) {
            localeTagFlow.value = tag
            setLocaleTags += tag
        }

        override suspend fun setOnboardingSeen() {
            onboardingSeenFlow.value = true
        }
    }
}

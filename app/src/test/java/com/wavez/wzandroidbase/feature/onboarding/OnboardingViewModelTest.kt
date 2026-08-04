package com.wavez.wzandroidbase.feature.onboarding

import app.cash.turbine.test
import com.wavez.base.testing.MainDispatcherRule
import com.wavez.wzandroidbase.feature.settings.SettingsRepository
import com.wavez.wzandroidbase.feature.settings.ThemeMode
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `finish marks onboarding as seen`() = runTest {
        val repository = FakeSettingsRepository()
        val viewModel = OnboardingViewModel(repository)

        viewModel.events.test {
            viewModel.finish()
            advanceUntilIdle()

            assertEquals(OnboardingDoneEvent, awaitItem())
            assertTrue(repository.onboardingSeenFlow.value)
        }
    }

    @Test
    fun `skip dismisses without marking onboarding as seen`() = runTest {
        val repository = FakeSettingsRepository()
        val viewModel = OnboardingViewModel(repository)

        viewModel.events.test {
            viewModel.skip()
            advanceUntilIdle()

            assertEquals(OnboardingDoneEvent, awaitItem())
            assertFalse(repository.onboardingSeenFlow.value)
        }
    }

    private class FakeSettingsRepository : SettingsRepository {
        val onboardingSeenFlow = MutableStateFlow(false)
        override val themeMode = MutableStateFlow(ThemeMode.System)
        override val localeTag = MutableStateFlow<String?>(null)
        override val onboardingSeen = onboardingSeenFlow

        override suspend fun awaitLoaded() = Unit

        override suspend fun isOnboardingSeen(): Boolean = onboardingSeenFlow.value

        override suspend fun setThemeMode(mode: ThemeMode) = Unit
        override suspend fun setLocale(tag: String?) = Unit
        override suspend fun setOnboardingSeen() {
            onboardingSeenFlow.value = true
        }
    }
}

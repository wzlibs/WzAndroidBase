package com.wavez.wzandroidbase.feature.settings

import app.cash.turbine.test
import com.wavez.base.testing.MainDispatcherRule
import com.wavez.base.update.NoOpUpdateChecker
import com.wavez.base.update.UpdateChecker
import com.wavez.base.update.UpdateInfo
import com.wavez.wzandroidbase.AppLinks
import java.util.Optional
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

    private val appLinks = AppLinks(
        playStoreUrl = "https://play.google.com/store/apps/details?id=test",
        feedbackEmail = "feedback@test",
    )

    private fun viewModel(
        repository: SettingsRepository = FakeSettingsRepository(),
        updateChecker: Optional<UpdateChecker> = Optional.empty(),
    ) = SettingsViewModel(repository, updateChecker, appLinks)

    @Test
    fun `exposes the repository theme and locale state`() {
        val repository = FakeSettingsRepository().apply {
            themeModeFlow.value = ThemeMode.Dark
            localeTagFlow.value = "vi"
        }
        val viewModel = viewModel(repository)

        assertEquals(ThemeMode.Dark, viewModel.themeMode.value)
        assertEquals("vi", viewModel.localeTag.value)
    }

    @Test
    fun `selectThemeMode persists the choice`() = runTest {
        val repository = FakeSettingsRepository()
        val viewModel = viewModel(repository)

        viewModel.selectThemeMode(ThemeMode.Dark)
        advanceUntilIdle()

        assertEquals(ThemeMode.Dark, repository.setThemeModes.single())
    }

    @Test
    fun `selectLocale persists the tag including null`() = runTest {
        val repository = FakeSettingsRepository()
        val viewModel = viewModel(repository)

        viewModel.selectLocale("vi")
        advanceUntilIdle()
        viewModel.selectLocale(null)
        advanceUntilIdle()

        assertEquals(listOf("vi", null), repository.setLocaleTags)
    }

    @Test
    fun `openRate emits RateAppEvent`() = runTest {
        val viewModel = viewModel()

        viewModel.events.test {
            viewModel.openRate()
            assertEquals(RateAppEvent, awaitItem())
        }
    }

    @Test
    fun `openShare emits ShareAppEvent`() = runTest {
        val viewModel = viewModel()

        viewModel.events.test {
            viewModel.openShare()
            assertEquals(ShareAppEvent, awaitItem())
        }
    }

    @Test
    fun `openFeedback emits FeedbackAppEvent`() = runTest {
        val viewModel = viewModel()

        viewModel.events.test {
            viewModel.openFeedback()
            assertEquals(FeedbackAppEvent, awaitItem())
        }
    }

    @Test
    fun `checkForUpdates exposes an update dialog when the checker reports one`() = runTest {
        val checker: UpdateChecker = object : UpdateChecker {
            override suspend fun checkCurrentVersion(): UpdateInfo? =
                UpdateInfo(latestVersionCode = 10, minVersionCode = 8, releaseNotes = "fixes")
        }
        val viewModel = viewModel(updateChecker = Optional.of(checker))

        viewModel.checkForUpdates()
        advanceUntilIdle()

        assertEquals(
            UpdateAvailableEvent(UpdateInfo(10, 8, "fixes"), appLinks.playStoreUrl),
            viewModel.updateDialog.value,
        )
    }

    @Test
    fun `checkForUpdates without an update leaves the dialog cleared and emits NoUpdateEvent`() = runTest {
        val checker: UpdateChecker = object : UpdateChecker {
            override suspend fun checkCurrentVersion(): UpdateInfo? = null
        }
        val viewModel = viewModel(updateChecker = Optional.of(checker))

        viewModel.events.test {
            viewModel.checkForUpdates()
            advanceUntilIdle()

            assertEquals(null, viewModel.updateDialog.value)
            assertEquals(NoUpdateEvent, awaitItem())
        }
    }

    @Test
    fun `checkForUpdates without a bound checker falls back to no update`() = runTest {
        val viewModel = viewModel()

        viewModel.events.test {
            viewModel.checkForUpdates()
            advanceUntilIdle()

            assertEquals(null, viewModel.updateDialog.value)
            assertEquals(NoUpdateEvent, awaitItem())
        }
    }

    @Test
    fun `dismissUpdateDialog clears the pending update`() = runTest {
        val checker: UpdateChecker = object : UpdateChecker {
            override suspend fun checkCurrentVersion(): UpdateInfo? = UpdateInfo(10, 8)
        }
        val viewModel = viewModel(updateChecker = Optional.of(checker))
        viewModel.checkForUpdates()
        advanceUntilIdle()
        assertEquals(true, viewModel.updateDialog.value != null)

        viewModel.dismissUpdateDialog()

        assertEquals(null, viewModel.updateDialog.value)
    }

    @Test
    fun `NoOpUpdateChecker reports no update`() = runTest {
        assertEquals(null, NoOpUpdateChecker().checkCurrentVersion())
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

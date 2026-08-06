package com.wz.base.core.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsRepositoryTest {
    private fun createStore(): DataStore<Preferences> {
        val file = File.createTempFile("settings", ".preferences_pb")
        file.deleteOnExit()
        return PreferenceDataStoreFactory.create(produceFile = { file })
    }

    private fun createRepo(dataStore: DataStore<Preferences>): SettingsRepository = SettingsRepository(dataStore)

    @Test
    fun `onboarding done defaults false and persists`() =
        runTest {
            val repo = createRepo(createStore())
            assertFalse(repo.onboardingDone.first())
            repo.setOnboardingDone(true)
            assertTrue(repo.onboardingDone.first())
        }

    @Test
    fun `rate prompt not shown below threshold`() =
        runTest {
            val repo = createRepo(createStore())
            repeat(3) { repo.recordLaunch() }
            assertFalse(repo.shouldShowRatePrompt())
        }

    @Test
    fun `rate prompt shows once after threshold`() =
        runTest {
            val repo = createRepo(createStore())
            repeat(SettingsRepository.RATE_PROMPT_AFTER_LAUNCHES) { repo.recordLaunch() }
            assertTrue(repo.shouldShowRatePrompt())
            assertFalse(repo.shouldShowRatePrompt())
        }

    @Test
    fun `theme and locale persist`() =
        runTest {
            val repo = createRepo(createStore())
            repo.setThemeMode(SettingsRepository.THEME_DARK)
            repo.setLocaleTag(SettingsRepository.LOCALE_VI)
            assertTrue(repo.themeMode.first() == SettingsRepository.THEME_DARK)
            assertTrue(repo.localeTag.first() == SettingsRepository.LOCALE_VI)
        }
}

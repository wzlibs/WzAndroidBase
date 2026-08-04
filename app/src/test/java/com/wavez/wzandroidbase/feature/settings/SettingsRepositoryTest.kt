package com.wavez.wzandroidbase.feature.settings

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import com.wavez.base.datastore.PreferencesStore
import com.wavez.base.testing.MainDispatcherRule
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsRepositoryTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `defaults to System theme, system locale, not on-boarded`() = runTest {
        val repository = createRepository(backgroundScope)

        assertEquals(ThemeMode.System, repository.themeMode.value)
        assertEquals(null, repository.localeTag.value)
        assertEquals(false, repository.onboardingSeen.value)
    }

    @Test
    fun `setThemeMode updates the emitted value`() = runTest {
        val repository = createRepository(backgroundScope)

        repository.setThemeMode(ThemeMode.Dark)

        assertEquals(ThemeMode.Dark, repository.themeMode.value)
    }

    @Test
    fun `setLocale stores the tag and null resets to system`() = runTest {
        val repository = createRepository(backgroundScope)

        repository.setLocale("vi")
        assertEquals("vi", repository.localeTag.value)

        repository.setLocale(null)
        assertEquals(null, repository.localeTag.value)
    }

    @Test
    fun `setOnboardingSeen flips the flag to true`() = runTest {
        val repository = createRepository(backgroundScope)

        repository.setOnboardingSeen()

        assertEquals(true, repository.onboardingSeen.value)
    }

    @Test
    fun `awaitLoaded loads persisted values over the defaults`() = runTest {
        val store = PreferencesStore(
            PreferenceDataStoreFactory.create(
                scope = backgroundScope,
                produceFile = { File.createTempFile("settings", ".preferences_pb") },
            ),
        )
        val repository = DefaultSettingsRepository(store)
        repository.setThemeMode(ThemeMode.Dark)
        repository.setLocale("vi")
        repository.setOnboardingSeen()

        // A fresh repository instance over the same DataStore must load the persisted values.
        val reloaded = DefaultSettingsRepository(store)
        reloaded.awaitLoaded()

        assertEquals(ThemeMode.Dark, reloaded.themeMode.value)
        assertEquals("vi", reloaded.localeTag.value)
        assertEquals(true, reloaded.onboardingSeen.value)
    }

    @Test
    fun `isOnboardingSeen reflects the persisted flag`() = runTest {
        val repository = createRepository(backgroundScope)
        assertEquals(false, repository.isOnboardingSeen())

        repository.setOnboardingSeen()
        assertEquals(true, repository.isOnboardingSeen())
    }

    private fun createRepository(scope: CoroutineScope): DefaultSettingsRepository =
        DefaultSettingsRepository(
            preferencesStore = PreferencesStore(
                PreferenceDataStoreFactory.create(
                    scope = scope,
                    produceFile = { File.createTempFile("settings", ".preferences_pb") },
                ),
            ),
        )
}

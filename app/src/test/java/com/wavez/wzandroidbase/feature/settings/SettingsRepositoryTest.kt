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

    private fun createRepository(scope: CoroutineScope): DefaultSettingsRepository =
        DefaultSettingsRepository(
            preferencesStore = PreferencesStore(
                PreferenceDataStoreFactory.create(
                    scope = scope,
                    produceFile = { File.createTempFile("settings", ".preferences_pb") },
                ),
            ),
            scope = scope,
        )
}

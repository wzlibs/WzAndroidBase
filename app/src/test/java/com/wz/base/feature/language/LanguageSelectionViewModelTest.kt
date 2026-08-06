package com.wz.base.feature.language

import com.wz.base.core.analytics.NoOpAnalyticsTracker
import com.wz.base.core.data.local.datastore.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verifyBlocking

@OptIn(ExperimentalCoroutinesApi::class)
class LanguageSelectionViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val settingsRepository: SettingsRepository = mock()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): LanguageSelectionViewModel = LanguageSelectionViewModel(settingsRepository, NoOpAnalyticsTracker())

    @Test
    fun `next with a language persists locale`() {
        createViewModel().next(SettingsRepository.LOCALE_VI)
        dispatcher.scheduler.runCurrent()

        verifyBlocking(settingsRepository) { setLocaleTag(SettingsRepository.LOCALE_VI) }
    }

    @Test
    fun `next with system persists system tag`() {
        createViewModel().next(SettingsRepository.LOCALE_SYSTEM)
        dispatcher.scheduler.runCurrent()

        verifyBlocking(settingsRepository) { setLocaleTag(SettingsRepository.LOCALE_SYSTEM) }
    }
}

package com.wz.base.language

import com.wz.base.common.NavTarget
import com.wz.base.common.Navigator
import com.wz.base.datastore.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verifyBlocking

@OptIn(ExperimentalCoroutinesApi::class)
class LanguageSelectionViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val navigator = FakeNavigator()
    private val settingsRepository: SettingsRepository = mock()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): LanguageSelectionViewModel = LanguageSelectionViewModel(settingsRepository, navigator)

    @Test
    fun `next with a language persists locale and routes to onboarding`() {
        createViewModel().next(SettingsRepository.LOCALE_VI)
        dispatcher.scheduler.runCurrent()

        verifyBlocking(settingsRepository) { setLocaleTag(SettingsRepository.LOCALE_VI) }
        assertEquals(NavTarget.Onboarding, navigator.target)
    }

    @Test
    fun `next with system persists system tag and routes to onboarding`() {
        createViewModel().next(SettingsRepository.LOCALE_SYSTEM)
        dispatcher.scheduler.runCurrent()

        verifyBlocking(settingsRepository) { setLocaleTag(SettingsRepository.LOCALE_SYSTEM) }
        assertEquals(NavTarget.Onboarding, navigator.target)
    }

    private class FakeNavigator : Navigator {
        var target: NavTarget? = null

        override fun navigate(target: NavTarget) {
            this.target = target
        }
    }
}

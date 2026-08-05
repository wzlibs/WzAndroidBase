package com.wz.base.feature.onboarding

import com.wz.base.common.NavTarget
import com.wz.base.common.Navigator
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

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val settingsRepository: SettingsRepository = mock()
    private val navigator: Navigator = mock()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): OnboardingViewModel = OnboardingViewModel(settingsRepository, navigator)

    @Test
    fun `starts on first page`() {
        assertEquals(0, createViewModel().currentPage.value)
    }

    @Test
    fun `onPageSelected updates current page`() {
        val vm = createViewModel()
        vm.onPageSelected(2)
        assertEquals(2, vm.currentPage.value)
    }

    @Test
    fun `getStarted persists flag and navigates to home`() =
        runTest {
            val vm = createViewModel()
            vm.getStarted()
            dispatcher.scheduler.advanceUntilIdle()
            verify(settingsRepository).setOnboardingDone(true)
            verify(navigator).navigate(NavTarget.Home)
        }

    @Test
    fun `skip persists flag and navigates to home`() =
        runTest {
            val vm = createViewModel()
            vm.skip()
            dispatcher.scheduler.advanceUntilIdle()
            verify(settingsRepository).setOnboardingDone(true)
            verify(navigator).navigate(NavTarget.Home)
        }
}

package com.wz.base.feature.onboarding

import com.wz.base.core.analytics.NoOpAnalyticsTracker
import com.wz.base.core.data.local.datastore.SettingsRepository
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

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): OnboardingViewModel = OnboardingViewModel(settingsRepository, NoOpAnalyticsTracker())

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
    fun `getStarted persists flag`() =
        runTest {
            val vm = createViewModel()
            vm.getStarted()
            dispatcher.scheduler.advanceUntilIdle()
            verify(settingsRepository).setOnboardingDone(true)
        }

    @Test
    fun `skip persists flag`() =
        runTest {
            val vm = createViewModel()
            vm.skip()
            dispatcher.scheduler.advanceUntilIdle()
            verify(settingsRepository).setOnboardingDone(true)
        }
}

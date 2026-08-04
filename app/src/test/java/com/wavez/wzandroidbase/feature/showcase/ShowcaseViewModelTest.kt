package com.wavez.wzandroidbase.feature.showcase

import app.cash.turbine.test
import com.wavez.base.testing.MainDispatcherRule
import com.wavez.wzandroidbase.navigation.AppTarget
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ShowcaseViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(UnconfinedTestDispatcher())

    @Test
    fun `exposes repository state`() {
        val viewModel = ShowcaseViewModel(FakeShowcaseRepository)

        assertEquals(FakeShowcaseRepository.state, viewModel.state.value)
    }

    @Test
    fun `openCompose emits a navigation event`() = runTest {
        val viewModel = ShowcaseViewModel(FakeShowcaseRepository)

        viewModel.events.test {
            viewModel.openCompose()

            assertEquals(NavigateShowcaseEvent(AppTarget.ComposeShowcase), awaitItem())
        }
    }

    private data object FakeShowcaseRepository : ShowcaseRepository {
        val state = ShowcaseUiState("Test", "Test description")

        override fun load() = state
    }
}

package com.wavez.base.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UiStateTest {

    @Test
    fun `dataOrNull returns data when Success`() {
        val state: UiState<Int> = UiState.Success(42)
        assertEquals(42, state.dataOrNull())
    }

    @Test
    fun `dataOrNull returns null when Loading`() {
        val state: UiState<Int> = UiState.Loading
        assertNull(state.dataOrNull())
    }

    @Test
    fun `dataOrNull returns null when Error`() {
        val state: UiState<Int> = UiState.Error(AppError.Unknown(null))
        assertNull(state.dataOrNull())
    }
}

package com.wz.base.feature.auth

import com.wz.base.common.ApiResult
import com.wz.base.common.NavTarget
import com.wz.base.common.Navigator
import com.wz.base.feature.auth.data.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val repository: AuthRepository = mock()
    private val navigator: Navigator = mock()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): AuthViewModel = AuthViewModel(repository, navigator)

    @Test
    fun `starts in login mode`() {
        assertTrue(createViewModel().isLogin)
    }

    @Test
    fun `switchMode toggles register`() {
        val vm = createViewModel()
        vm.switchMode(AuthViewModel.Mode.REGISTER)
        assertFalse(vm.isLogin)
    }

    @Test
    fun `validation rejects empty email`() {
        val vm = createViewModel()
        vm.onEmailChange("")
        vm.onPasswordChange("secret123")
        vm.submit()
        assertEquals("Email is required", vm.fieldErrors.value.email)
    }

    @Test
    fun `validation rejects malformed email`() {
        val vm = createViewModel()
        vm.onEmailChange("not-an-email")
        vm.onPasswordChange("secret123")
        vm.submit()
        assertEquals("Invalid email address", vm.fieldErrors.value.email)
    }

    @Test
    fun `validation rejects short password`() {
        val vm = createViewModel()
        vm.onEmailChange("a@b.com")
        vm.onPasswordChange("123")
        vm.submit()
        assertEquals("Password must be at least 6 characters", vm.fieldErrors.value.password)
    }

    @Test
    fun `validation rejects mismatched confirm in register`() {
        val vm = createViewModel()
        vm.switchMode(AuthViewModel.Mode.REGISTER)
        vm.onNameChange("John")
        vm.onEmailChange("a@b.com")
        vm.onPasswordChange("secret123")
        vm.onConfirmPasswordChange("different")
        vm.submit()
        assertEquals("Passwords do not match", vm.fieldErrors.value.confirmPassword)
    }

    @Test
    fun `login success navigates to home`() =
        runTest {
            whenever(repository.login(any(), any())).thenReturn(ApiResult.Success(Unit))
            val vm = createViewModel()
            vm.onEmailChange("a@b.com")
            vm.onPasswordChange("secret123")
            vm.submit()
            dispatcher.scheduler.advanceUntilIdle()
            verify(navigator).navigate(NavTarget.Home)
        }

    @Test
    fun `register success navigates to home`() =
        runTest {
            whenever(repository.register(any(), any(), any())).thenReturn(ApiResult.Success(Unit))
            val vm = createViewModel()
            vm.switchMode(AuthViewModel.Mode.REGISTER)
            vm.onNameChange("John")
            vm.onEmailChange("a@b.com")
            vm.onPasswordChange("secret123")
            vm.onConfirmPasswordChange("secret123")
            vm.submit()
            dispatcher.scheduler.advanceUntilIdle()
            verify(navigator).navigate(NavTarget.Home)
        }

    @Test
    fun `login failure emits error state`() =
        runTest {
            whenever(repository.login(any(), any())).thenReturn(
                ApiResult.Error(com.wz.base.common.AppError.Auth),
            )
            val vm = createViewModel()
            vm.onEmailChange("a@b.com")
            vm.onPasswordChange("secret123")
            vm.submit()
            dispatcher.scheduler.advanceUntilIdle()
            assertTrue(vm.uiState.value is com.wz.base.common.UiState.Error)
        }
}

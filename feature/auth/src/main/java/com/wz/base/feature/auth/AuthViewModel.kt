package com.wz.base.feature.auth

import androidx.lifecycle.viewModelScope
import com.wz.base.common.ApiResult
import com.wz.base.common.AppError
import com.wz.base.common.BaseViewModel
import com.wz.base.common.NavTarget
import com.wz.base.common.Navigator
import com.wz.base.common.UiEvent
import com.wz.base.common.UiState
import com.wz.base.feature.auth.data.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Login/register form state + auth actions. Emits [UiState] for loading/errors and navigates
 * to Home on success.
 */
@HiltViewModel
class AuthViewModel
    @Inject
    constructor(
        private val repository: AuthRepository,
        private val navigator: Navigator,
    ) : BaseViewModel<Unit>() {
        private val _mode = MutableStateFlow(Mode.LOGIN)
        val mode: StateFlow<Mode> = _mode.asStateFlow()

        private val _fields =
            MutableStateFlow(
                Fields(email = "", password = "", name = "", confirmPassword = ""),
            )
        val fields: StateFlow<Fields> = _fields.asStateFlow()

        private val _fieldErrors = MutableStateFlow(FieldErrors())
        val fieldErrors: StateFlow<FieldErrors> = _fieldErrors.asStateFlow()

        val isLogin: Boolean
            get() = _mode.value == Mode.LOGIN

        fun switchMode(mode: Mode) {
            _mode.value = mode
        }

        fun onEmailChange(value: String) {
            _fields.value = _fields.value.copy(email = value)
        }

        fun onPasswordChange(value: String) {
            _fields.value = _fields.value.copy(password = value)
        }

        fun onNameChange(value: String) {
            _fields.value = _fields.value.copy(name = value)
        }

        fun onConfirmPasswordChange(value: String) {
            _fields.value = _fields.value.copy(confirmPassword = value)
        }

        fun submit() {
            val errors = validate()
            _fieldErrors.value = errors
            if (!errors.hasErrors) {
                executeAuth()
            }
        }

        private fun validate(): FieldErrors {
            val fields = _fields.value
            val emailError =
                when {
                    fields.email.isBlank() -> EMAIL_REQUIRED
                    !EMAIL_REGEX.matches(fields.email) -> EMAIL_INVALID
                    else -> null
                }
            val passwordError =
                when {
                    fields.password.length < PASSWORD_MIN_LENGTH -> PASSWORD_TOO_SHORT
                    else -> null
                }
            val nameError =
                if (_mode.value == Mode.REGISTER && fields.name.isBlank()) {
                    NAME_REQUIRED
                } else {
                    null
                }
            val confirmError =
                if (
                    _mode.value == Mode.REGISTER && fields.confirmPassword != fields.password
                ) {
                    PASSWORD_MISMATCH
                } else {
                    null
                }
            return FieldErrors(emailError, passwordError, nameError, confirmError)
        }

        private fun executeAuth() {
            viewModelScope.launch {
                setState(UiState.Loading)
                val result =
                    if (isLogin) {
                        repository.login(_fields.value.email, _fields.value.password)
                    } else {
                        repository.register(
                            name = _fields.value.name,
                            email = _fields.value.email,
                            password = _fields.value.password,
                        )
                    }
                handleResult(result)
            }
        }

        private fun handleResult(result: ApiResult<Unit>) {
            when (result) {
                is ApiResult.Success -> {
                    setState(UiState.Idle)
                    navigator.navigate(NavTarget.Home)
                }

                is ApiResult.Error -> {
                    setState(
                        UiState.Error(
                            message = result.error.toUserMessage(),
                            retry = { submit() },
                        ),
                    )
                    sendEvent(UiEvent.ShowError(result.error.toUserMessage()))
                }
            }
        }

        private fun AppError.toUserMessage(): String =
            when (this) {
                is AppError.Network -> "Network error. Check your connection."
                is AppError.Timeout -> "Request timed out."
                is AppError.Auth -> "Invalid credentials."
                is AppError.Business -> message ?: "Request failed."
                is AppError.Server -> "Server error ($code)."
                is AppError.Unknown -> "Something went wrong."
            }

        enum class Mode {
            LOGIN,
            REGISTER,
        }

        data class Fields(
            val email: String,
            val password: String,
            val name: String,
            val confirmPassword: String,
        )

        data class FieldErrors(
            val email: String? = null,
            val password: String? = null,
            val name: String? = null,
            val confirmPassword: String? = null,
        ) {
            val hasErrors: Boolean
                get() = email != null || password != null || name != null || confirmPassword != null
        }

        private companion object {
            const val EMAIL_REQUIRED = "Email is required"
            const val EMAIL_INVALID = "Invalid email address"
            const val PASSWORD_TOO_SHORT = "Password must be at least 6 characters"
            const val PASSWORD_MIN_LENGTH = 6
            const val NAME_REQUIRED = "Name is required"
            const val PASSWORD_MISMATCH = "Passwords do not match"
            val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        }
    }

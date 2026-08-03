package com.wavez.base.common

sealed interface AppError {
    data class Network(val cause: Throwable) : AppError
    data class Http(val code: Int) : AppError
    data class Unknown(val cause: Throwable?) : AppError
    data class Validation(val message: String) : AppError
}

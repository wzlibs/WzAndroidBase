package com.wavez.base.network

import com.wavez.base.common.AppError
import com.wavez.base.common.UiState
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

suspend fun <T> safeApiCall(
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    block: suspend () -> T,
): UiState<T> = withContext(dispatcher) {
    try {
        UiState.Success(block())
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: IOException) {
        UiState.Error(AppError.Network(exception))
    } catch (exception: HttpException) {
        UiState.Error(AppError.Http(exception.code()))
    } catch (exception: SerializationException) {
        UiState.Error(AppError.Unknown(exception))
    } catch (exception: Exception) {
        UiState.Error(AppError.Unknown(exception))
    }
}

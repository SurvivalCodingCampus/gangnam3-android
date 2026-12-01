package com.suwonsmartapp.recipeapp.core.network

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.serialization.SerializationException
import java.net.SocketException

// 상태 코드 확인 + 예외를 NetworkError로 바꾸는 공통 처리 (Repository에서 같이 씀)
suspend fun <T, R> safeCall(
    request: suspend () -> Response<T>,
    transform: (T) -> R,
): Result<R, NetworkError> {
    try {
        val response = request()

        when {
            response.statusCode.isServerError() -> return Result.Error(NetworkError.SERVER_ERR)
            response.statusCode.isClientError() -> return Result.Error(NetworkError.CLIENT_ERR)
        }

        val body = response.body ?: return Result.Error(NetworkError.NULL_DATA_ERR)

        return Result.Success(transform(body))
    } catch (_: SerializationException) {
        return Result.Error(NetworkError.PARSE_ERR)
    } catch (_: SocketException) {
        return Result.Error(NetworkError.NO_INTERNET_ERR)
    } catch (_: TimeoutCancellationException) {
        return Result.Error(NetworkError.TIMEOUT_ERR)
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        return Result.Error(NetworkError.UNKNOWN_ERR)
    }
}

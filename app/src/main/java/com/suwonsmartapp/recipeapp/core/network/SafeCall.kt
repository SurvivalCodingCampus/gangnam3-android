package com.suwonsmartapp.recipeapp.core.network

import com.suwonsmartapp.recipeapp.core.domain.DataError
import com.suwonsmartapp.recipeapp.core.domain.Result
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.serialization.SerializationException
import java.net.SocketException

// 예외 + 상태 코드를 DataError.Network로 바꾸는 공통 처리 (원본 예외는 위 레이어로 올리지 않음)
suspend fun <T, R> safeCall(
    request: suspend () -> Response<T>,
    transform: (T) -> R,
): Result<R, DataError.Network> {
    val response = try {
        request()
    } catch (_: SerializationException) {
        return Result.Error(DataError.Network.SERIALIZATION)
    } catch (_: SocketException) {
        return Result.Error(DataError.Network.NO_INTERNET)
    } catch (_: TimeoutCancellationException) {
        return Result.Error(DataError.Network.REQUEST_TIMEOUT)
    } catch (e: CancellationException) {
        // 새 요청으로 이전 요청이 취소된 것 -> 에러가 아니니까 그대로 던짐
        throw e
    } catch (_: Exception) {
        return Result.Error(DataError.Network.UNKNOWN)
    }

    return responseToResult(response, transform)
}

fun <T, R> responseToResult(
    response: Response<T>,
    transform: (T) -> R,
): Result<R, DataError.Network> {
    val error = response.statusCode.toDataError()
    if (error != null) return Result.Error(error)

    // 2xx인데 body가 없으면 응답 형식이 잘못된 것
    val body = response.body ?: return Result.Error(DataError.Network.SERIALIZATION)
    return try {
        Result.Success(transform(body))
    } catch (_: SerializationException) {
        Result.Error(DataError.Network.SERIALIZATION)
    }
}

// 성공(2xx)이면 null
private fun StatusCode.toDataError(): DataError.Network? = when {
    isSuccess() -> null
    this == StatusCode.BadRequest -> DataError.Network.BAD_REQUEST
    this == StatusCode.Unauthorized -> DataError.Network.UNAUTHORIZED
    this == StatusCode.Forbidden -> DataError.Network.FORBIDDEN
    this == StatusCode.NotFound -> DataError.Network.NOT_FOUND
    this == StatusCode.RequestTimeout -> DataError.Network.REQUEST_TIMEOUT
    this == StatusCode.Conflict -> DataError.Network.CONFLICT
    this == StatusCode.PayloadTooLarge -> DataError.Network.PAYLOAD_TOO_LARGE
    this == StatusCode.TooManyRequests -> DataError.Network.TOO_MANY_REQUESTS
    this == StatusCode.ServiceUnavailable -> DataError.Network.SERVICE_UNAVAILABLE
    isServerError() -> DataError.Network.SERVER_ERROR
    else -> DataError.Network.UNKNOWN
}

package com.suwonsmartapp.recipeapp.auth.data.repositories

import com.suwonsmartapp.recipeapp.auth.data.datasources.AuthDataSource
import com.suwonsmartapp.recipeapp.auth.data.mappers.toModel
import com.suwonsmartapp.recipeapp.auth.data.models.SignInRequestDto
import com.suwonsmartapp.recipeapp.auth.domain.entities.Auth
import com.suwonsmartapp.recipeapp.auth.domain.repositories.AuthRepository
import com.suwonsmartapp.recipeapp.core.network.NetworkError
import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.core.network.StatusCode
import java.net.SocketException
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.serialization.SerializationException

class AuthRepositoryImpl @Inject constructor(
    private val dataSource: AuthDataSource,
) : AuthRepository {
    override suspend fun signIn(email: String, password: String): Result<Auth, NetworkError> {
        try {
            val request = SignInRequestDto(email = email, password = password)
            val response = dataSource.signIn(request)

            when {
                response.statusCode.isServerError() -> return Result.Error(NetworkError.SERVER_ERR)
                // 401만 계정 틀림으로 따로 구분
                response.statusCode == StatusCode.Unauthorized -> return Result.Error(NetworkError.UNAUTHORIZED_ERR)
                response.statusCode.isClientError() -> return Result.Error(NetworkError.CLIENT_ERR)
            }

            val responseDto = response.body ?: return Result.Error(NetworkError.NULL_DATA_ERR)

            return Result.Success(responseDto.toModel())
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
}

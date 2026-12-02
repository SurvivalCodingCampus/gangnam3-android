package com.suwonsmartapp.recipeapp.profile.data.repositories

import com.suwonsmartapp.recipeapp.core.network.NetworkError
import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.profile.data.datasources.UserDataSource
import com.suwonsmartapp.recipeapp.profile.data.mappers.toModel
import com.suwonsmartapp.recipeapp.profile.domain.entities.User
import com.suwonsmartapp.recipeapp.profile.domain.repositories.UserRepository
import java.net.SocketException
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.serialization.SerializationException

class UserRepositoryImpl @Inject constructor(
    private val dataSource: UserDataSource,
) : UserRepository {
    override suspend fun getUser(): Result<User, NetworkError> {
        try {
            delay(1.seconds)
            val response = dataSource.getUser()

            when {
                response.statusCode.isServerError() -> return Result.Error(NetworkError.SERVER_ERR)
                response.statusCode.isClientError() -> return Result.Error(NetworkError.CLIENT_ERR)
            }

            val userDto = response.body ?: return Result.Error(NetworkError.NULL_DATA_ERR)

            return Result.Success(userDto.toModel())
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

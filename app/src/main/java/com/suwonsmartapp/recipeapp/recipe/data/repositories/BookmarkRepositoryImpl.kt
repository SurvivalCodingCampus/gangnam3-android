package com.suwonsmartapp.recipeapp.recipe.data.repositories

import com.suwonsmartapp.recipeapp.core.network.NetworkError
import com.suwonsmartapp.recipeapp.core.network.Response
import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.recipe.data.datasources.BookmarkDataSource
import com.suwonsmartapp.recipeapp.recipe.data.mappers.toModel
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Recipe
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.BookmarkRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.serialization.SerializationException
import java.net.SocketException
import kotlin.time.Duration.Companion.seconds

class BookmarkRepositoryImpl(
    private val dataSource: BookmarkDataSource,
) : BookmarkRepository {
    override suspend fun getBookmarkedRecipes(
        category: String?,
    ): Result<List<Recipe>, NetworkError> = safeCall(
        request = {
            delay(1.seconds)
            dataSource.getBookmarkedRecipes(category = category)
        },
        transform = { body -> body.recipes.map { it.toModel() } },
    )

    override suspend fun getBookmarkIds(): Result<Set<Long>, NetworkError> = safeCall(
        request = { dataSource.getBookmarkIds() },
        transform = { body -> body.toSet() },
    )

    override suspend fun addBookmark(recipeId: Long): Result<Unit, NetworkError> = safeCall(
        request = { dataSource.addBookmark(recipeId) },
        transform = {},
    )

    override suspend fun removeBookmark(recipeId: Long): Result<Unit, NetworkError> = safeCall(
        request = { dataSource.removeBookmark(recipeId) },
        transform = {},
    )

    // 상태 코드 확인 + 예외를 NetworkError로 바꾸는 공통 처리
    private suspend fun <T, R> safeCall(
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
}

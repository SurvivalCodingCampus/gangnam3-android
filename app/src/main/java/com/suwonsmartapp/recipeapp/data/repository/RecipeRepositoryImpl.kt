package com.suwonsmartapp.recipeapp.data.repository

import com.suwonsmartapp.recipeapp.data.remote.dto.RecipeDto
import com.suwonsmartapp.recipeapp.data.remote.dto.RecipesResponseDto
import com.suwonsmartapp.recipeapp.data.remote.dto.toDomain
import com.suwonsmartapp.recipeapp.domain.model.Recipe
import com.suwonsmartapp.recipeapp.domain.repository.RecipeRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * 로컬/원격 레시피 API 서버와 통신하는 [RecipeRepository] 구현체입니다.
 */
class RecipeRepositoryImpl(
    private val baseUrl: String,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val json: Json = Json { ignoreUnknownKeys = true },
) : RecipeRepository {

    companion object {
        private const val CONNECT_TIMEOUT_MS = 5_000
        private const val READ_TIMEOUT_MS = 5_000
    }

    override suspend fun getRecipes(): List<Recipe> = withContext(ioDispatcher) {
        val body = fetchJson("/recipes")
            ?: throw IllegalStateException("레시피 목록 엔드포인트(/recipes)를 찾을 수 없습니다.")
        json.decodeFromString<RecipesResponseDto>(body).recipes.map { it.toDomain() }
    }

    override suspend fun getRecipe(id: String): Recipe? = withContext(ioDispatcher) {
        val encodedId = URLEncoder.encode(id, StandardCharsets.UTF_8.name())
        val body = fetchJson("/recipes/$encodedId") ?: return@withContext null
        json.decodeFromString<RecipeDto>(body).toDomain()
    }

    private fun fetchJson(path: String): String? {
        val normalizedBase = baseUrl.trimEnd('/')
        val connection = (URL("$normalizedBase$path").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("Accept", "application/json")
        }

        return try {
            val code = connection.responseCode
            if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                return null
            }
            if (code !in 200..299) {
                val errorBody = connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                throw IllegalStateException("HTTP $code 요청 실패 ($path): $errorBody")
            }
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }
}

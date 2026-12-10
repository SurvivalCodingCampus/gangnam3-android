package com.suwonsmartapp.recipeapp.recipe.data.repositories

import com.suwonsmartapp.recipeapp.core.domain.DataError
import com.suwonsmartapp.recipeapp.core.domain.Result
import com.suwonsmartapp.recipeapp.core.network.safeCall
import com.suwonsmartapp.recipeapp.recipe.data.datasources.RecipeDataSource
import com.suwonsmartapp.recipeapp.recipe.data.mappers.toModel
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Recipe
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.RecipeRepository
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

// 서버(RecipeDataSource)에서 레시피를 받아옴
class RemoteRecipeRepository(
    private val dataSource: RecipeDataSource,
) : RecipeRepository {
    override suspend fun getRecipes(
        query: String?,
        rate: Int?,
        category: String?,
        sort: String?,
    ): Result<List<Recipe>, DataError.Network> = safeCall(
        request = {
            // 로딩 화면 확인용 가짜 지연
            delay(1.seconds)
            dataSource.getRecipes(query = query, rate = rate, category = category, sort = sort)
        },
        transform = { body -> body.recipes.map { it.toModel() } },
    )
}

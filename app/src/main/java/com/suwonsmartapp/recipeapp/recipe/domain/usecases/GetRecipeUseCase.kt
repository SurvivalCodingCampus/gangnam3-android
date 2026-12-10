package com.suwonsmartapp.recipeapp.recipe.domain.usecases

import com.suwonsmartapp.recipeapp.core.domain.DataError
import com.suwonsmartapp.recipeapp.core.domain.Result
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Recipe
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.RecipeRepository

// id로 레시피 하나를 찾아줌 (없으면 NOT_FOUND)
class GetRecipeUseCase(
    private val recipeRepository: RecipeRepository,
) {
    suspend fun execute(recipeId: Long): Result<Recipe, DataError.Network> {
        return when (val result = recipeRepository.getRecipes()) {
            is Result.Success -> result.data.find { it.id == recipeId }
                ?.let { Result.Success(it) }
                ?: Result.Error(DataError.Network.NOT_FOUND)

            is Result.Error -> result
        }
    }
}

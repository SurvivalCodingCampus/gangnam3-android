package com.suwonsmartapp.recipeapp.recipe.domain.usecases

import com.suwonsmartapp.recipeapp.core.network.NetworkError
import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Recipe
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.RecipeRepository

// id로 레시피 하나를 찾아줌 (없으면 NULL_DATA_ERR)
class GetRecipeUseCase(
    private val recipeRepository: RecipeRepository,
) {
    suspend operator fun invoke(recipeId: Long): Result<Recipe, NetworkError> {
        return when (val result = recipeRepository.getRecipes()) {
            is Result.Success -> {
                val recipe = result.value.find { it.id == recipeId }
                if (recipe != null) Result.Success(recipe) else Result.Error(NetworkError.NULL_DATA_ERR)
            }

            is Result.Error -> result
        }
    }
}

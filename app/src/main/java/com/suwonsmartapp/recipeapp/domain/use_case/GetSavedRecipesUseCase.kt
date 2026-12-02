package com.suwonsmartapp.recipeapp.domain.use_case

import com.suwonsmartapp.recipeapp.core.Result
import com.suwonsmartapp.recipeapp.domain.model.Recipe
import com.suwonsmartapp.recipeapp.domain.repository.RecipeRepository

class GetSavedRecipesUseCase(
    private val repository: RecipeRepository,
) {

    suspend fun execute(): Result<List<Recipe>, String> {
        return try {
            Result.Success(repository.getRecipes())
        } catch (e: Exception) {
            Result.Error("레시피 가져오기 에러")
        }
    }
}
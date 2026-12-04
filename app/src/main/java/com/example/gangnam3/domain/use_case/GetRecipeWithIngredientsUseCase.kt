package com.example.gangnam3.domain.use_case

import com.example.gangnam3.core.util.Result
import com.example.gangnam3.domain.model.Ingredient
import com.example.gangnam3.domain.model.Recipe
import com.example.gangnam3.domain.repository.IngredientRepository
import com.example.gangnam3.domain.repository.RecipeRepository

data class RecipeIngredientsBundle(
    val recipe: Recipe,
    val ingredients: List<Ingredient>
)

class GetRecipeWithIngredientsUseCase(
    private val recipeRepository: RecipeRepository,
    private val ingredientRepository: IngredientRepository
) {
    suspend fun execute(recipeId: Int): Result<RecipeIngredientsBundle> {
        return try {
            val recipe = recipeRepository.getRecipeById(recipeId)
                ?: return Result.Error("레시피를 찾을 수 없습니다. (id=$recipeId)")
            val ingredients = ingredientRepository.getIngredientsByRecipeId(recipeId)
            Result.Success(
                RecipeIngredientsBundle(
                    recipe = recipe,
                    ingredients = ingredients
                )
            )
        } catch (e: Exception) {
            Result.Error(
                message = "레시피 상세 정보를 불러오는데 실패했습니다: ${e.message}",
                throwable = e
            )
        }
    }
}
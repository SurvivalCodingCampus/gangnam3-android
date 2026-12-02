package com.example.gangnam3.domain.use_case

import com.example.gangnam3.core.util.Result
import com.example.gangnam3.domain.model.RecipeDetails
import com.example.gangnam3.domain.repository.IngredientRepository
import com.example.gangnam3.domain.repository.ProcedureRepository
import com.example.gangnam3.domain.repository.RecipeRepository

class GetRecipeDetailsUseCase(
    private val recipeRepository: RecipeRepository,
    private val ingredientRepository: IngredientRepository,
    private val procedureRepository: ProcedureRepository
) {
    suspend fun execute(recipeId: Int): Result<RecipeDetails> {
        return try {
            val recipe = recipeRepository.getRecipeById(recipeId)
                ?: return Result.Error("레시피를 찾을 수 없습니다. (id=$recipeId)")

            val ingredients = ingredientRepository.getIngredientsByRecipeId(recipeId)
            val procedures = procedureRepository.getProceduresByRecipeId(recipeId)

            Result.Success(
                RecipeDetails(
                    recipe = recipe,
                    ingredients = ingredients,
                    procedures = procedures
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
package com.suwonsmartapp.recipeapp.recipe.domain.usecases

import com.suwonsmartapp.recipeapp.core.network.NetworkError
import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.recipe.domain.entities.RecipeDetails
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.IngredientRepository
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.ProcedureRepository

// 레시피(GetRecipeUseCase) + 재료 원본(IngredientRepository) + 조리 순서(ProcedureRepository)를 합침
// 하나라도 실패하면 그 에러를 그대로 돌려줌
class GetRecipeDetailsUseCase(
    private val getRecipeUseCase: GetRecipeUseCase,
    private val ingredientRepository: IngredientRepository,
    private val procedureRepository: ProcedureRepository,
) {
    suspend operator fun invoke(recipeId: Long): Result<RecipeDetails, NetworkError> {
        val recipe = when (val result = getRecipeUseCase(recipeId)) {
            is Result.Success -> result.value
            is Result.Error -> return result
        }

        val ingredients = when (val result = ingredientRepository.getIngredients()) {
            is Result.Success -> result.value
            is Result.Error -> return result
        }

        val procedures = when (val result = procedureRepository.getProcedures(recipeId)) {
            is Result.Success -> result.value
            is Result.Error -> return result
        }

        // 레시피 안의 재료 정보를 재료 원본(이름, 이미지)으로 덮어씀, 원본에 없으면 그대로
        val ingredientById = ingredients.associateBy { it.id }
        val recipeIngredients = recipe.ingredients.map { recipeIngredient ->
            val ingredient = ingredientById[recipeIngredient.ingredient.id]
            if (ingredient != null) recipeIngredient.copy(ingredient = ingredient) else recipeIngredient
        }

        return Result.Success(
            RecipeDetails(
                recipe = recipe,
                ingredients = recipeIngredients,
                procedures = procedures,
            ),
        )
    }
}

package com.suwonsmartapp.recipeapp.recipe.domain.usecases

import com.suwonsmartapp.recipeapp.core.network.NetworkError
import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.recipe.domain.entities.RecipeDetails
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.IngredientRepository
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.ProcedureRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

// 레시피(GetRecipeUseCase) + 재료 원본(IngredientRepository) + 조리 순서(ProcedureRepository)를 합침
// 하나라도 실패하면 그 에러를 그대로 돌려줌
class GetRecipeDetailsUseCase(
    private val getRecipeUseCase: GetRecipeUseCase,
    private val ingredientRepository: IngredientRepository,
    private val procedureRepository: ProcedureRepository,
) {
    suspend operator fun invoke(recipeId: Long): Result<RecipeDetails, NetworkError> = coroutineScope {
        // 세 요청은 서로 독립적이라 동시에 보내고, 모두 끝날 때까지 기다림
        val recipeDeferred = async { getRecipeUseCase(recipeId) }
        val ingredientsDeferred = async { ingredientRepository.getIngredients() }
        val proceduresDeferred = async { procedureRepository.getProcedures(recipeId) }

        val recipeResult = recipeDeferred.await()
        val ingredientsResult = ingredientsDeferred.await()
        val proceduresResult = proceduresDeferred.await()

        val recipe = when (recipeResult) {
            is Result.Success -> recipeResult.value
            is Result.Error -> return@coroutineScope recipeResult
        }

        val ingredients = when (ingredientsResult) {
            is Result.Success -> ingredientsResult.value
            is Result.Error -> return@coroutineScope ingredientsResult
        }

        val procedures = when (proceduresResult) {
            is Result.Success -> proceduresResult.value
            is Result.Error -> return@coroutineScope proceduresResult
        }

        // 레시피 안의 재료 정보를 재료 원본(이름, 이미지)으로 덮어씀, 원본에 없으면 그대로
        val ingredientById = ingredients.associateBy { it.id }
        val recipeIngredients = recipe.ingredients.map { recipeIngredient ->
            val ingredient = ingredientById[recipeIngredient.ingredient.id]
            if (ingredient != null) recipeIngredient.copy(ingredient = ingredient) else recipeIngredient
        }

        Result.Success(
            RecipeDetails(
                recipe = recipe,
                ingredients = recipeIngredients,
                procedures = procedures,
            ),
        )
    }
}

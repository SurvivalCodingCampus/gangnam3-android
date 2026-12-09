package com.suwonsmartapp.recipeapp.recipe.domain.usecases

import com.suwonsmartapp.recipeapp.core.domain.DataError
import com.suwonsmartapp.recipeapp.core.domain.Result
import com.suwonsmartapp.recipeapp.recipe.domain.entities.RecipeDetails
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.ProcedureRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

// 레시피(GetRecipeUseCase) + 조리 순서(ProcedureRepository)를 합침
// 하나라도 실패하면 그 에러를 그대로 돌려줌
class GetRecipeDetailsUseCase(
    private val getRecipeUseCase: GetRecipeUseCase,
    private val procedureRepository: ProcedureRepository,
) {
    suspend fun execute(recipeId: Long): Result<RecipeDetails, DataError.Network> = coroutineScope {
        // 두 요청은 서로 독립적이라 동시에 보내고, 모두 끝날 때까지 기다림
        val recipeDeferred = async { getRecipeUseCase.execute(recipeId) }
        val proceduresDeferred = async { procedureRepository.getProcedures(recipeId) }

        val recipe = when (val result = recipeDeferred.await()) {
            is Result.Success -> result.data
            is Result.Error -> return@coroutineScope result
        }

        val procedures = when (val result = proceduresDeferred.await()) {
            is Result.Success -> result.data
            is Result.Error -> return@coroutineScope result
        }

        Result.Success(
            RecipeDetails(
                recipe = recipe,
                ingredients = recipe.ingredients,
                procedures = procedures,
            ),
        )
    }
}

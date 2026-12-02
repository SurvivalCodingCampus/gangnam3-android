package com.suwonsmartapp.recipeapp.recipe.domain.usecases

import com.suwonsmartapp.recipeapp.core.network.NetworkError
import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.recipe.domain.entities.RecipeDetails
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.ProcedureRepository
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

// 레시피(GetRecipeUseCase) + 조리 순서(ProcedureRepository)를 합침
// 하나라도 실패하면 그 에러를 그대로 돌려줌
class GetRecipeDetailsUseCase @Inject constructor(
    private val getRecipeUseCase: GetRecipeUseCase,
    private val procedureRepository: ProcedureRepository,
) {
    suspend operator fun invoke(recipeId: Long): Result<RecipeDetails, NetworkError> = coroutineScope {
        // 두 요청은 서로 독립적이라 동시에 보내고, 모두 끝날 때까지 기다림
        val recipeDeferred = async { getRecipeUseCase(recipeId) }
        val proceduresDeferred = async { procedureRepository.getProcedures(recipeId) }

        val recipeResult = recipeDeferred.await()
        val proceduresResult = proceduresDeferred.await()

        val recipe = when (recipeResult) {
            is Result.Success -> recipeResult.value
            is Result.Error -> return@coroutineScope recipeResult
        }

        val procedures = when (proceduresResult) {
            is Result.Success -> proceduresResult.value
            is Result.Error -> return@coroutineScope proceduresResult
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

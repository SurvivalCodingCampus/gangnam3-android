package com.suwonsmartapp.recipeapp.domain.use_case

import com.suwonsmartapp.recipeapp.core.Result
import com.suwonsmartapp.recipeapp.domain.model.Recipe
import com.suwonsmartapp.recipeapp.domain.repository.RecipeRepository
import kotlin.coroutines.cancellation.CancellationException

// 저장한 레시피 목록을 가져온다
class GetSavedRecipesUseCase(
    private val repository: RecipeRepository,
) {
    suspend fun execute(): Result<List<Recipe>, String> {
        return try {
            Result.Success(repository.getRecipes())
        } catch (e: CancellationException) {
            throw e // 코루틴 취소는 에러로 삼키지 않는다
        } catch (e: Exception) {
            Result.Error("레시피 가져오기 에러")
        }
    }
}

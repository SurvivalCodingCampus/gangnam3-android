package com.suwonsmartapp.recipeapp.recipe.domain.usecases

import com.suwonsmartapp.recipeapp.core.network.NetworkError
import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Recipe
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.BookmarkRepository
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.RecipeRepository
import javax.inject.Inject

// 북마크 id(BookmarkRepository) + 레시피 정보(RecipeRepository)를 합쳐서 저장된 레시피 목록을 만듦
class GetSavedRecipesUseCase @Inject constructor(
    private val recipeRepository: RecipeRepository,
    private val bookmarkRepository: BookmarkRepository,
) {
    suspend operator fun invoke(): Result<List<Recipe>, NetworkError> {
        val bookmarkIds = when (val result = bookmarkRepository.getBookmarkIds()) {
            is Result.Success -> result.value
            is Result.Error -> return result
        }

        return when (val result = recipeRepository.getRecipes()) {
            is Result.Success -> Result.Success(result.value.filter { it.id in bookmarkIds })
            is Result.Error -> result
        }
    }
}

package com.example.gangnam3.domain.use_case

import com.example.gangnam3.core.util.Result
import com.example.gangnam3.domain.model.Recipe
import com.example.gangnam3.domain.repository.BookmarkRepository
import com.example.gangnam3.domain.repository.RecipeRepository

class GetSavedRecipesUseCase(
    private val bookmarkRepository: BookmarkRepository,
    private val recipeRepository: RecipeRepository
) {
    suspend fun execute(): Result<List<Recipe>> {
        return try {
            val savedIds = bookmarkRepository.getSavedRecipeIds()
            val savedRecipes = recipeRepository.getRecipesByIds(savedIds)
                .map { it.copy(isBookmarked = true) }

            Result.Success(savedRecipes)
        } catch (e: Exception) {
            Result.Error(
                message = "북마크된 레시피를 불러오는데 실패했습니다: ${e.message}",
                throwable = e
            )
        }
    }
}
package com.suwonsmartapp.recipeapp.recipe.domain.usecases

import com.suwonsmartapp.recipeapp.recipe.domain.entities.Recipe
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.BookmarkRepository
import kotlinx.coroutines.flow.Flow

// 저장된 레시피 목록 (북마크가 바뀌면 새 목록이 자동으로 옴)
class GetSavedRecipesUseCase(
    private val bookmarkRepository: BookmarkRepository,
) {
    operator fun invoke(): Flow<List<Recipe>> = bookmarkRepository.getBookmarkedRecipes()
}

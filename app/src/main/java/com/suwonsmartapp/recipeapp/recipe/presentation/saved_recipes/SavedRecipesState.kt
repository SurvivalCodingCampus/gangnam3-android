package com.suwonsmartapp.recipeapp.recipe.presentation.saved_recipes

import com.suwonsmartapp.recipeapp.core.presentation.util.UiText
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Recipe

// 화면 전체 상태
data class SavedRecipesState(
    // 화면에 들어오자마자 불러오므로 처음엔 Loading
    val result: SavedRecipesResult = SavedRecipesResult.Loading,
)

// 불러온 결과 (한 번에 하나의 상태만 가능)
sealed interface SavedRecipesResult {
    data object Loading : SavedRecipesResult

    data class Success(val recipes: List<Recipe>) : SavedRecipesResult

    data class Error(val message: UiText) : SavedRecipesResult
}

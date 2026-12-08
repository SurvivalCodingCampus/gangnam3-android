package com.suwonsmartapp.recipeapp.recipe.presentation.saved_recipes

import com.suwonsmartapp.recipeapp.recipe.domain.entities.Recipe

// 화면 전체 상태
data class SavedRecipesUiState(
    // 화면에 들어오자마자 불러오므로 처음엔 Loading
    val result: SavedRecipesResult = SavedRecipesResult.Loading,
    // 목록에서 바로 빼지 않고 아이콘만 바꾸기 위해 해제한 id만 따로 보관
    val unbookmarkedIds: Set<Long> = emptySet(),
)

// 불러온 결과 (한 번에 하나의 상태만 가능)
sealed interface SavedRecipesResult {
    data object Loading : SavedRecipesResult

    data class Success(val recipes: List<Recipe>) : SavedRecipesResult

    data class Error(val message: String) : SavedRecipesResult
}

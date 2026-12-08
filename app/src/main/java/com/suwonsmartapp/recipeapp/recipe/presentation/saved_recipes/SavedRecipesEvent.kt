package com.suwonsmartapp.recipeapp.recipe.presentation.saved_recipes

// 한 번만 처리하면 되는 일회성 이벤트 (ViewModel -> 화면)
sealed interface SavedRecipesEvent {
    // 레시피 상세로 이동 (화면 이동은 Root가 처리)
    data class NavigateToRecipeDetail(val recipeId: Long) : SavedRecipesEvent
}

package com.suwonsmartapp.recipeapp.recipe.presentation.saved_recipes

// 한 번만 처리하면 되는 일회성 이벤트 (화면 이동, 스낵바는 Root가 처리)
sealed interface SavedRecipesEvent {
    data class NavigateToRecipeDetail(val recipeId: Long) : SavedRecipesEvent
    data object ShowLastRecipeMessage : SavedRecipesEvent
}

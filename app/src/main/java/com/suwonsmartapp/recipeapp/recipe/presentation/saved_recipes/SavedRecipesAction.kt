package com.suwonsmartapp.recipeapp.recipe.presentation.saved_recipes

sealed interface SavedRecipesAction {
    data class OnBookmarkClick(val recipeId: Long) : SavedRecipesAction
    data class OnRecipeClick(val recipeId: Long) : SavedRecipesAction

    // 목록 맨 아래에 도착함 (Root가 스크롤 위치를 보고 보냄)
    data object OnScrolledToEnd : SavedRecipesAction
}

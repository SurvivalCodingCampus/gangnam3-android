package com.suwonsmartapp.recipeapp.presentation.saved_recipes

sealed interface SavedRecipesAction {
    data class OnRecipeClick(val recipeId: String) : SavedRecipesAction
    data class ToggleBookmark(val recipeId: String) : SavedRecipesAction
}


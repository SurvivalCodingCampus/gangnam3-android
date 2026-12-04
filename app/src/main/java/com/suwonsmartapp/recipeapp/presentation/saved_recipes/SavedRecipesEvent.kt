package com.suwonsmartapp.recipeapp.presentation.saved_recipes

sealed interface SavedRecipesEvent {
    data class ShowErrorMessage(val message: String) : SavedRecipesEvent
    data class NavigateToDetail(val recipeId: String) : SavedRecipesEvent
}
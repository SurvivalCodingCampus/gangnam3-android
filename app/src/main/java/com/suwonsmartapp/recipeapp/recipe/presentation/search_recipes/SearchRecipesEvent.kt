package com.suwonsmartapp.recipeapp.recipe.presentation.search_recipes

sealed interface SearchRecipesEvent {
    data object ShowFilterAppliedMessage : SearchRecipesEvent
    data object ShowFilterCanceledMessage : SearchRecipesEvent
}
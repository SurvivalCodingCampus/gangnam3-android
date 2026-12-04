package com.suwonsmartapp.recipeapp.recipe.presentation.search_recipes

sealed interface SearchRecipesEvent {
    data object FilterAccept : SearchRecipesEvent
    data object FilterCancel : SearchRecipesEvent
}
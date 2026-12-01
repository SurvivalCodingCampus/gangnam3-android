package com.suwonsmartapp.recipeapp.recipe.presentation.saved_recipes

import com.suwonsmartapp.recipeapp.recipe.domain.entities.Recipe

sealed interface SavedRecipesState {
    data object Loading : SavedRecipesState

    data class Error(val errorMessage: String) : SavedRecipesState

    data class Success(val recipes: List<Recipe>) : SavedRecipesState
}

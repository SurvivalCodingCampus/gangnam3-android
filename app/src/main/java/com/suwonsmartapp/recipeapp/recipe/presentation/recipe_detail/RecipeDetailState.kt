package com.suwonsmartapp.recipeapp.recipe.presentation.recipe_detail

import com.suwonsmartapp.recipeapp.recipe.domain.entities.RecipeDetails

sealed interface RecipeDetailState {
    data object Loading : RecipeDetailState

    data class Error(val errorMessage: String) : RecipeDetailState

    data class Success(val details: RecipeDetails) : RecipeDetailState
}

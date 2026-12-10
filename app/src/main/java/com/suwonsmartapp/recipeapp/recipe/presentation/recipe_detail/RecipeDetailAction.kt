package com.suwonsmartapp.recipeapp.recipe.presentation.recipe_detail

sealed interface RecipeDetailAction {
    data class OnTabSelect(val tab: RecipeDetailTab) : RecipeDetailAction
    data object OnBackClick : RecipeDetailAction
}

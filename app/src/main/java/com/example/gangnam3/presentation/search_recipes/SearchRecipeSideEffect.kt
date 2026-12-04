package com.example.gangnam3.presentation.search_recipes

sealed interface SearchRecipeSideEffect {
    data class ShowToast(val message: String) : SearchRecipeSideEffect
    data object DismissFilterBottomSheet : SearchRecipeSideEffect
    data class NavigateToRecipeDetail(val recipeId: Int) : SearchRecipeSideEffect
    data object NavigateBack : SearchRecipeSideEffect
}
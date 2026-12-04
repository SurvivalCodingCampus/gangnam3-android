package com.example.gangnam3.presentation.search_recipes

sealed interface SearchRecipeAction {
    data class SearchKeywordChanged(val query: String) : SearchRecipeAction
    data class FilterApplied(
        val time: String,
        val minRate: Int,
        val category: String
    ) : SearchRecipeAction
    data class BookmarkToggled(val recipeId: String) : SearchRecipeAction
    data object OpenFilterSheet : SearchRecipeAction
    data object DismissFilterSheet : SearchRecipeAction
    data class RecipeClicked(val recipeId: Int) : SearchRecipeAction
    data object BackClicked : SearchRecipeAction
}
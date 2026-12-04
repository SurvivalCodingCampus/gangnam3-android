package com.example.gangnam3.presentation.search_recipes

sealed interface SearchRecipeEvent {
    data class ShowSnackbar(val message: String) : SearchRecipeEvent
    data class NavigateToRecipeDetail(val recipeId: Int) : SearchRecipeEvent
    data object NavigateBack : SearchRecipeEvent
}

// 기존 SearchRecipeAction에 필터 취소 액션 추가
sealed interface SearchRecipeAction {
    data class SearchKeywordChanged(val query: String) : SearchRecipeAction
    data class FilterApplied(
        val time: String,
        val minRate: Int,
        val category: String
    ) : SearchRecipeAction
    data object FilterCancelled : SearchRecipeAction
    data class BookmarkToggled(val recipeId: String) : SearchRecipeAction
    data object OpenFilterSheet : SearchRecipeAction
    data class RecipeClicked(val recipeId: Int) : SearchRecipeAction
    data object BackClicked : SearchRecipeAction
}
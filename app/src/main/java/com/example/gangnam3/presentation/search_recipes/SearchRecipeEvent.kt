package com.example.gangnam3.presentation.search_recipes

/** ViewModel이 한 번만 보내는 UI 이벤트. Root에서 LaunchedEffect로 받아 처리한다. */
sealed interface SearchRecipeEvent {
    data class ShowSnackbar(val message: String) : SearchRecipeEvent
    data class NavigateToRecipeDetail(val recipeId: Int) : SearchRecipeEvent
    data object NavigateBack : SearchRecipeEvent
}

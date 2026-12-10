package com.suwonsmartapp.recipeapp.recipe.presentation.search_recipes

// 한 번만 처리하면 되는 일회성 이벤트 (화면 이동, 스낵바는 Root가 처리)
sealed interface SearchRecipesEvent {
    data object ShowFilterAppliedMessage : SearchRecipesEvent
    data object ShowFilterCanceledMessage : SearchRecipesEvent
    data object NavigateBack : SearchRecipesEvent
}

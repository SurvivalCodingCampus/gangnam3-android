package com.suwonsmartapp.recipeapp.recipe.presentation.recipe_detail

// 한 번만 처리하면 되는 일회성 이벤트 (화면 이동은 Root가 처리)
sealed interface RecipeDetailEvent {
    data object NavigateBack : RecipeDetailEvent
}

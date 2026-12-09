package com.suwonsmartapp.recipeapp.recipe.presentation.home

import com.suwonsmartapp.recipeapp.recipe.presentation.model.FilterCategory

sealed interface HomeAction {
    data class OnCategorySelect(val category: FilterCategory) : HomeAction
    data class OnBookmarkClick(val recipeId: Long) : HomeAction
    data object OnSearchClick : HomeAction

    // 아직 기능 없음 (버튼만 있음)
    data object OnFilterClick : HomeAction
}

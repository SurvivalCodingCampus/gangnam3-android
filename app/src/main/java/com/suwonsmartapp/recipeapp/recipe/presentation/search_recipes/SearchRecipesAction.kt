package com.suwonsmartapp.recipeapp.recipe.presentation.search_recipes

import com.suwonsmartapp.recipeapp.recipe.presentation.model.FilterCategory
import com.suwonsmartapp.recipeapp.recipe.presentation.model.FilterRate
import com.suwonsmartapp.recipeapp.recipe.presentation.model.FilterTime

sealed interface SearchRecipesAction {
    data class OnQueryChange(val query: String) : SearchRecipesAction

    // 필터 하단 시트에서 Filter 버튼 클릭
    data class OnFilterApply(
        val time: FilterTime,
        val minRate: FilterRate?, // null이면 별점 필터 없음
        val category: FilterCategory,
    ) : SearchRecipesAction

    // 필터 버튼 클릭 (하단 시트 열기)
    data object OnFilterClick : SearchRecipesAction

    // 하단 시트 닫기
    data object OnFilterDismiss : SearchRecipesAction

    data object OnBackClick : SearchRecipesAction
}

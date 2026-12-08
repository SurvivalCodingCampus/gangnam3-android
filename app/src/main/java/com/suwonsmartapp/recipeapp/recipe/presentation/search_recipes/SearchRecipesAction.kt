package com.suwonsmartapp.recipeapp.recipe.presentation.search_recipes

import com.suwonsmartapp.recipeapp.recipe.presentation.model.FilterCategory
import com.suwonsmartapp.recipeapp.recipe.presentation.model.FilterRate
import com.suwonsmartapp.recipeapp.recipe.presentation.model.FilterTime

// Intent (사용자 행동): 화면에서 일어나는 모든 이벤트를 하나의 타입으로 모음
sealed interface SearchRecipesAction {
    // 검색어 입력
    data class SearchKeywordChanged(val query: String) : SearchRecipesAction

    // 필터 하단 시트에서 Filter 버튼 클릭
    data class FilterApplied(
        val time: FilterTime,
        val minRate: FilterRate?, // null이면 별점 필터 없음
        val category: FilterCategory,
    ) : SearchRecipesAction

    // 필터 버튼 클릭 (하단 시트 열기)
    data object FilterClick : SearchRecipesAction

    // 하단 시트 닫기
    data object FilterDismissed : SearchRecipesAction

    // 뒤로가기 버튼 클릭 (네비게이션이라 Root에서 처리)
    data object BackClick : SearchRecipesAction
}

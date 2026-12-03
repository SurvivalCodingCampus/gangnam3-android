package com.suwonsmartapp.recipeapp.presentation.search_recipes

// 검색 화면에서 유저가 할 수 있는 모든 액션 (Intent)
sealed interface SearchRecipesAction {
    // 검색어 입력
    data class SearchKeywordChanged(val query: String) : SearchRecipesAction

    // 필터 적용 (time, category 는 FilterTime, FilterCategory 의 name)
    data class FilterApplied(
        val time: String,
        val minRate: Int,
        val category: String,
    ) : SearchRecipesAction

    // 북마크 토글
    data class BookmarkToggled(val recipeId: String) : SearchRecipesAction
}

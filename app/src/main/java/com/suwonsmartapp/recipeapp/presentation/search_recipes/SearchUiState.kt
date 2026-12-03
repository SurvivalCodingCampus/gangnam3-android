package com.suwonsmartapp.recipeapp.presentation.search_recipes

import com.suwonsmartapp.recipeapp.domain.model.Recipe

// 검색 화면이 그리는 모든 값을 하나로 모은 상태
// (검색어, 로딩 여부, 필터 조건, 레시피 결과 리스트, 북마크)
data class SearchUiState(
    // 전체 레시피 목록 (초기 데이터)
    val recipes: List<Recipe> = emptyList(),
    // 필터링된 레시피 목록
    val filteredRecipes: List<Recipe> = emptyList(),
    // 검색어
    val query: String = "",
    // 로딩 중인지 여부
    val isLoading: Boolean = false,
    // 필터 조건 (time, rate, category)
    val filterSearchState: FilterSearchState = FilterSearchState(),
    // 북마크한 레시피 id
    val bookmarkedIds: Set<String> = emptySet(),
)
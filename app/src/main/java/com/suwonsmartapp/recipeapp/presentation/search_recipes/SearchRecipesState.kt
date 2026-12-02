package com.suwonsmartapp.recipeapp.presentation.search_recipes

import com.suwonsmartapp.recipeapp.domain.model.Recipe

// 검색화면은 로딩 중에도 검색어가 유지되어야 해서 data class로
data class SearchRecipesState(
    // 전체 레시피 목록 (초기 데이터)
    val recipes: List<Recipe> = emptyList(),
    // 필터링된 레시피 목록
    val filteredRecipes: List<Recipe> = emptyList(),
    // 검색어
    val query: String = "",
    // 로딩 중인지 여부
    val isLoading: Boolean = false,
    val filterSearchState: FilterSearchState = FilterSearchState()
)
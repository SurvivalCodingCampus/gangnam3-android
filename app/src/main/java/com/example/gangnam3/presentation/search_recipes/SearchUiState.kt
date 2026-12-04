package com.example.gangnam3.presentation.search_recipes

import com.example.gangnam3.domain.model.Recipe

data class SearchFilter(
    val time: String = "All",
    val minRate: Int = 0,
    val category: String = "All"
)

data class SearchUiState(
    val query: String = "",
    val isLoading: Boolean = false,
    val filter: SearchFilter = SearchFilter(),
    val recipes: List<Recipe> = emptyList(),
    val isFilterSheetVisible: Boolean = false,
    val sectionTitle: String = "Recent Search"
)
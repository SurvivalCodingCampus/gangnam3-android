package com.suwonsmartapp.recipeapp.recipe.presentation.home

import com.suwonsmartapp.recipeapp.core.presentation.util.UiText
import com.suwonsmartapp.recipeapp.profile.domain.entities.User
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Recipe
import com.suwonsmartapp.recipeapp.recipe.presentation.model.FilterCategory

// 홈 화면 전체 상태
data class HomeState(
    // 불러오기 전이거나 실패하면 null
    val user: User? = null,
    val selectedCategory: FilterCategory = FilterCategory.ALL,
    // 화면에 들어오자마자 불러오므로 처음엔 Loading
    val result: HomeResult = HomeResult.Loading,
    // 불러온 레시피는 전부 북마크된 상태 -> 해제한 것만 저장
    val unbookmarkedIds: Set<Long> = emptySet(),
) {
    // 해제 목록에 없으면 북마크된 것
    fun isBookmarked(recipeId: Long): Boolean = recipeId !in unbookmarkedIds
}

// 레시피 목록 결과 (한 번에 하나의 상태만 가능)
sealed interface HomeResult {
    data object Loading : HomeResult

    data class Success(val recipes: List<Recipe>) : HomeResult

    data class Error(val message: UiText) : HomeResult
}

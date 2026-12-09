package com.suwonsmartapp.recipeapp.recipe.presentation.recipe_detail

import com.suwonsmartapp.recipeapp.core.presentation.util.UiText
import com.suwonsmartapp.recipeapp.recipe.domain.entities.RecipeDetails

// 상세 화면 탭
enum class RecipeDetailTab(val label: String) {
    Ingredient("Ingredient"),
    Procedure("Procedure"),
}

// Loading / Error / Success는 동시에 있을 수 없음 -> sealed interface
sealed interface RecipeDetailState {
    data object Loading : RecipeDetailState

    data class Error(val message: UiText) : RecipeDetailState

    // 탭 선택, 표시용 문자열은 성공했을 때만 의미가 있어서 Success 안에 둠
    data class Success(
        val details: RecipeDetails,
        val reviewCountText: String,
        val selectedTab: RecipeDetailTab = RecipeDetailTab.Ingredient,
    ) : RecipeDetailState
}

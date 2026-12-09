package com.suwonsmartapp.recipeapp.recipe.presentation.saved_recipes

// Intent (사용자 행동): 화면에서 일어나는 모든 이벤트를 하나의 타입으로 모음
sealed interface SavedRecipesAction {
    // 북마크 아이콘 클릭
    data class BookmarkClick(val recipeId: Long) : SavedRecipesAction

    // 레시피 카드 클릭 (네비게이션이라 Root에서 처리)
    data class RecipeClick(val recipeId: Long) : SavedRecipesAction
}

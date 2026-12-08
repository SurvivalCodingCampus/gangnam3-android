package com.suwonsmartapp.recipeapp.recipe.presentation.search_recipes

// 한 번만 처리하면 되는 일회성 이벤트 (ViewModel -> 화면)
sealed interface SearchRecipesEvent {
    // 필터 적용 스낵바
    data object ShowFilterAppliedMessage : SearchRecipesEvent

    // 필터 취소 스낵바
    data object ShowFilterCanceledMessage : SearchRecipesEvent

    // 뒤로가기 버튼 클릭됨 (화면 이동은 Root가 처리)
    data object BackButtonClick : SearchRecipesEvent
}

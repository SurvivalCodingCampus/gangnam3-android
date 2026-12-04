package com.suwonsmartapp.recipeapp.presentation.search_recipes

// 검색 화면의 1회성 이벤트 (SideEffect)
// State 와 달리 한 번 처리하면 사라져야 하는 것들이다
// (State 에 넣으면 화면 회전 때 토스트가 또 뜬다)
sealed interface SearchSideEffect {
    // 네트워크 오류 토스트를 띄운다
    data object ShowNetworkErrorToast : SearchSideEffect

    // 필터 바텀시트를 닫는다
    data object CloseBottomSheet : SearchSideEffect
}

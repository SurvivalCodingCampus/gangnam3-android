package com.suwonsmartapp.recipeapp.auth.presentation.splash

// Intent (사용자 행동): 화면에서 일어나는 모든 이벤트를 하나의 타입으로 모음
sealed interface SplashAction {
    // Start Cooking 버튼 클릭 (네비게이션이라 Root에서 처리)
    data object OnStartClick : SplashAction
}

package com.suwonsmartapp.recipeapp.auth.presentation.splash

// 한 번만 처리하면 되는 일회성 이벤트 (ViewModel -> 화면)
sealed interface SplashEvent {
    // 네트워크 끊김 스낵바
    data object ShowNetworkDisconnectedMessage : SplashEvent

    // 네트워크 다시 연결됨 스낵바
    data object ShowNetworkConnectedMessage : SplashEvent

    // Start Cooking 버튼 클릭됨 (화면 이동은 Root가 처리)
    data object StartButtonClick : SplashEvent
}

package com.suwonsmartapp.recipeapp.auth.presentation.sign_up

// 한 번만 처리하면 되는 일회성 이벤트 (화면 이동은 Root가 처리)
sealed interface SignUpEvent {
    data object NavigateToMain : SignUpEvent
    data object NavigateToSignIn : SignUpEvent
}

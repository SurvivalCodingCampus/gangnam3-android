package com.suwonsmartapp.recipeapp.auth.presentation.sign_in

// 한 번만 처리하면 되는 일회성 이벤트 (화면 이동은 Root가 처리)
sealed interface SignInEvent {
    data object NavigateToMain : SignInEvent
    data object NavigateToSignUp : SignInEvent
}

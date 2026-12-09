package com.suwonsmartapp.recipeapp.auth.presentation.sign_in

import com.suwonsmartapp.recipeapp.core.presentation.util.UiText

// 로그인 화면 상태 (입력 폼이라 로딩 중에도 입력값이 유지되는 단일 data class)
data class SignInState(
    val email: String = "",
    val password: String = "",
    // 로그인 실패하면 보여줄 문구 (null이면 안 보임)
    val error: UiText? = null,
)

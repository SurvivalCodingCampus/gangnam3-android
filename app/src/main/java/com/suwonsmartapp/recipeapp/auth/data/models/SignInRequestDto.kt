package com.suwonsmartapp.recipeapp.auth.data.models

import kotlinx.serialization.Serializable

// 로그인 요청 (앱 → 서버)
@Serializable
data class SignInRequestDto(
    val email: String,
    val password: String,
)

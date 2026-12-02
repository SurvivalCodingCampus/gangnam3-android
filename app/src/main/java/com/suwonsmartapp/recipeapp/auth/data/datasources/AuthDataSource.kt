package com.suwonsmartapp.recipeapp.auth.data.datasources

import com.suwonsmartapp.recipeapp.auth.data.models.SignInRequestDto
import com.suwonsmartapp.recipeapp.auth.data.models.SignInResponseDto
import com.suwonsmartapp.recipeapp.core.network.Response

interface AuthDataSource {
    // 서버 쿼리 예: POST /sign-in (body: email, password) → 로그인 토큰
    suspend fun signIn(request: SignInRequestDto): Response<SignInResponseDto>
}

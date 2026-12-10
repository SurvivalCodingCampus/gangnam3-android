package com.suwonsmartapp.recipeapp.auth.domain.repositories

import com.suwonsmartapp.recipeapp.auth.domain.entities.Auth
import com.suwonsmartapp.recipeapp.core.domain.DataError
import com.suwonsmartapp.recipeapp.core.domain.Result

interface AuthRepository {
    // 로그인 (계정이 틀리면(401) UNAUTHORIZED)
    suspend fun signIn(email: String, password: String): Result<Auth, DataError.Network>
}

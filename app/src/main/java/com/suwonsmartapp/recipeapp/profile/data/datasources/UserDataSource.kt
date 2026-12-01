package com.suwonsmartapp.recipeapp.profile.data.datasources

import com.suwonsmartapp.recipeapp.core.network.Response
import com.suwonsmartapp.recipeapp.profile.data.models.UserDto

interface UserDataSource {
    // 서버 쿼리 예: /user → 로그인한 유저 정보
    suspend fun getUser(): Response<UserDto>
}

package com.suwonsmartapp.recipeapp.profile.domain.repositories

import com.suwonsmartapp.recipeapp.core.domain.DataError
import com.suwonsmartapp.recipeapp.core.domain.Result
import com.suwonsmartapp.recipeapp.profile.domain.entities.User

interface UserRepository {
    // 로그인한 유저 정보 (이름, 프로필 사진)
    suspend fun getUser(): Result<User, DataError.Network>
}

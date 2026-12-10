package com.suwonsmartapp.recipeapp.profile.data.repositories

import com.suwonsmartapp.recipeapp.core.domain.DataError
import com.suwonsmartapp.recipeapp.core.domain.Result
import com.suwonsmartapp.recipeapp.core.network.safeCall
import com.suwonsmartapp.recipeapp.profile.data.datasources.UserDataSource
import com.suwonsmartapp.recipeapp.profile.data.mappers.toModel
import com.suwonsmartapp.recipeapp.profile.domain.entities.User
import com.suwonsmartapp.recipeapp.profile.domain.repositories.UserRepository
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

class RemoteUserRepository(
    private val dataSource: UserDataSource,
) : UserRepository {
    override suspend fun getUser(): Result<User, DataError.Network> = safeCall(
        request = {
            // 로딩 화면 확인용 가짜 지연
            delay(1.seconds)
            dataSource.getUser()
        },
        transform = { body -> body.toModel() },
    )
}

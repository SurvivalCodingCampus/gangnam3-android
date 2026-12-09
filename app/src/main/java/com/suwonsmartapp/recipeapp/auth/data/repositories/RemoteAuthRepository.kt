package com.suwonsmartapp.recipeapp.auth.data.repositories

import com.suwonsmartapp.recipeapp.auth.data.datasources.AuthDataSource
import com.suwonsmartapp.recipeapp.auth.data.mappers.toModel
import com.suwonsmartapp.recipeapp.auth.data.models.SignInRequestDto
import com.suwonsmartapp.recipeapp.auth.domain.entities.Auth
import com.suwonsmartapp.recipeapp.auth.domain.repositories.AuthRepository
import com.suwonsmartapp.recipeapp.core.domain.DataError
import com.suwonsmartapp.recipeapp.core.domain.Result
import com.suwonsmartapp.recipeapp.core.network.safeCall

class RemoteAuthRepository(
    private val dataSource: AuthDataSource,
) : AuthRepository {
    override suspend fun signIn(email: String, password: String): Result<Auth, DataError.Network> = safeCall(
        request = { dataSource.signIn(SignInRequestDto(email = email, password = password)) },
        transform = { body -> body.toModel() },
    )
}

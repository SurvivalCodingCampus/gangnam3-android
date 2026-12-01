package com.suwonsmartapp.recipeapp.auth.data.mappers

import com.suwonsmartapp.recipeapp.auth.data.models.SignInResponseDto
import com.suwonsmartapp.recipeapp.auth.domain.entities.Auth

fun SignInResponseDto.toModel(): Auth = Auth(
    accessToken = accessToken.orEmpty(),
)

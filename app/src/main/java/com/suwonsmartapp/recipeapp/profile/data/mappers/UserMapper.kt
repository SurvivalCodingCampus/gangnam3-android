package com.suwonsmartapp.recipeapp.profile.data.mappers

import com.suwonsmartapp.recipeapp.profile.data.models.UserDto
import com.suwonsmartapp.recipeapp.profile.domain.entities.User

fun UserDto.toModel(): User = User(
    name = name.orEmpty(),
    profileUrl = profileUrl.orEmpty(),
)

fun User.toDto(): UserDto = UserDto(
    name = name,
    profileUrl = profileUrl,
)

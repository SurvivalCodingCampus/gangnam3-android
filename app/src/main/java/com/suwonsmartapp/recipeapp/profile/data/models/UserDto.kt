package com.suwonsmartapp.recipeapp.profile.data.models

import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val name: String? = null,
    val profileUrl: String? = null,
)

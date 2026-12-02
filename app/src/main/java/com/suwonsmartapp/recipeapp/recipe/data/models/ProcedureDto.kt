package com.suwonsmartapp.recipeapp.recipe.data.models

import kotlinx.serialization.Serializable

@Serializable
data class ProcedureDto(
    val recipeId: Long? = null,
    val step: Int? = null,
    val content: String? = null,
)

package com.suwonsmartapp.recipeapp.recipe.data.models

import kotlinx.serialization.Serializable

@Serializable
data class ProceduresResponseDto(
    val procedures: List<ProcedureDto> = listOf(),
)

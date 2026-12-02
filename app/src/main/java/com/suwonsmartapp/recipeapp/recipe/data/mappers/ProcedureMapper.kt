package com.suwonsmartapp.recipeapp.recipe.data.mappers

import com.suwonsmartapp.recipeapp.recipe.data.models.ProcedureDto
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Procedure

fun ProcedureDto.toModel(): Procedure = Procedure(
    recipeId = recipeId ?: 0L,
    step = step ?: 0,
    content = content.orEmpty(),
)

fun Procedure.toDto(): ProcedureDto = ProcedureDto(
    recipeId = recipeId,
    step = step,
    content = content,
)

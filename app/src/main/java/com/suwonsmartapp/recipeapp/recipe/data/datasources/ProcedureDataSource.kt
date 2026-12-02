package com.suwonsmartapp.recipeapp.recipe.data.datasources

import com.suwonsmartapp.recipeapp.core.network.Response
import com.suwonsmartapp.recipeapp.recipe.data.models.ProceduresResponseDto

interface ProcedureDataSource {
    // GET /procedures?recipeId=1 → 그 레시피의 조리 순서
    suspend fun getProcedures(recipeId: Long): Response<ProceduresResponseDto>
}

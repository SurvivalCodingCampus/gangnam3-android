package com.suwonsmartapp.recipeapp.recipe.domain.repositories

import com.suwonsmartapp.recipeapp.core.domain.DataError
import com.suwonsmartapp.recipeapp.core.domain.Result
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Procedure

interface ProcedureRepository {
    // 레시피 하나의 조리 순서 (서버가 step 순으로 내려줌)
    suspend fun getProcedures(recipeId: Long): Result<List<Procedure>, DataError.Network>
}

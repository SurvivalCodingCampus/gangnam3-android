package com.suwonsmartapp.recipeapp.recipe.data.repositories

import com.suwonsmartapp.recipeapp.core.network.NetworkError
import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.core.network.safeCall
import com.suwonsmartapp.recipeapp.recipe.data.datasources.ProcedureDataSource
import com.suwonsmartapp.recipeapp.recipe.data.mappers.toModel
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Procedure
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.ProcedureRepository

class ProcedureRepositoryImpl(
    private val dataSource: ProcedureDataSource,
) : ProcedureRepository {
    override suspend fun getProcedures(recipeId: Long): Result<List<Procedure>, NetworkError> = safeCall(
        request = { dataSource.getProcedures(recipeId) },
        // 서버 순서를 믿지 않고 step 순으로 정렬
        transform = { body -> body.procedures.map { it.toModel() }.sortedBy { it.step } },
    )
}

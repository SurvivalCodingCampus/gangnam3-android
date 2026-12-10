package com.suwonsmartapp.recipeapp.recipe.data.repositories

import com.suwonsmartapp.recipeapp.core.domain.DataError
import com.suwonsmartapp.recipeapp.core.domain.Result
import com.suwonsmartapp.recipeapp.core.network.safeCall
import com.suwonsmartapp.recipeapp.recipe.data.datasources.ProcedureDataSource
import com.suwonsmartapp.recipeapp.recipe.data.mappers.toModel
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Procedure
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.ProcedureRepository

class RemoteProcedureRepository(
    private val dataSource: ProcedureDataSource,
) : ProcedureRepository {
    override suspend fun getProcedures(recipeId: Long): Result<List<Procedure>, DataError.Network> = safeCall(
        request = { dataSource.getProcedures(recipeId) },
        transform = { body -> body.procedures.map { it.toModel() } },
    )
}

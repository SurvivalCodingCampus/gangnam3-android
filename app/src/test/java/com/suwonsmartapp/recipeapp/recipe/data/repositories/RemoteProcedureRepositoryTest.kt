@file:Suppress("NonAsciiCharacters")

package com.suwonsmartapp.recipeapp.recipe.data.repositories

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import com.suwonsmartapp.recipeapp.core.domain.DataError
import com.suwonsmartapp.recipeapp.core.domain.Result
import com.suwonsmartapp.recipeapp.core.network.StatusCode
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeProcedureDataSource
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class RemoteProcedureRepositoryTest {
    @Test
    fun `getProcedures - 해당 레시피의 조리 순서만 돌려준다`() = runTest {
        val procedures = (RemoteProcedureRepository(FakeProcedureDataSource()).getProcedures(1L) as Result.Success).data

        assertThat(procedures.map { it.step }).containsExactly(1, 2, 3, 4)
        assertThat(procedures.all { it.recipeId == 1L }).isTrue()
    }

    @Test
    fun `getProcedures - 서버 에러면 SERVER_ERROR`() = runTest {
        val repository = RemoteProcedureRepository(
            FakeProcedureDataSource(statusCode = StatusCode.InternalServerError),
        )

        assertThat(repository.getProcedures(1L)).isEqualTo(Result.Error(DataError.Network.SERVER_ERROR))
    }

    @Test
    fun `getProcedures - JSON이 깨졌으면 SERIALIZATION`() = runTest {
        val repository = RemoteProcedureRepository(FakeProcedureDataSource(proceduresJson = "{ broken"))

        assertThat(repository.getProcedures(1L)).isEqualTo(Result.Error(DataError.Network.SERIALIZATION))
    }
}

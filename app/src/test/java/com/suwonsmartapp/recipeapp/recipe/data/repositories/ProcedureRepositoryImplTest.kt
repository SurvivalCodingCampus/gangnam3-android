@file:Suppress("NonAsciiCharacters")

package com.suwonsmartapp.recipeapp.recipe.data.repositories

import com.suwonsmartapp.recipeapp.core.network.NetworkError
import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.core.network.StatusCode
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeProcedureDataSource
import kotlinx.coroutines.test.runTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class ProcedureRepositoryImplTest {
    @Test
    fun `getProcedures - 해당 레시피의 조리 순서만 step 순으로 돌려준다`() = runTest {
        // 서버가 순서를 섞어서 내려줘도 step 순으로 정렬
        val dataSource = FakeProcedureDataSource(
            proceduresJson = """
                { "procedures": [
                    { "recipeId": 1, "step": 2, "content": "b" },
                    { "recipeId": 2, "step": 1, "content": "x" },
                    { "recipeId": 1, "step": 1, "content": "a" }
                ] }
            """.trimIndent(),
        )

        val procedures = (ProcedureRepositoryImpl(dataSource).getProcedures(1L) as Result.Success).value

        assertThat(procedures.map { it.content }).containsExactly("a", "b")
    }

    @Test
    fun `getProcedures - 서버 에러면 SERVER_ERR`() = runTest {
        val repository = ProcedureRepositoryImpl(
            FakeProcedureDataSource(statusCode = StatusCode.InternalServerError),
        )

        assertThat(repository.getProcedures(1L)).isEqualTo(Result.Error(NetworkError.SERVER_ERR))
    }

    @Test
    fun `getProcedures - JSON이 깨졌으면 PARSE_ERR`() = runTest {
        val repository = ProcedureRepositoryImpl(FakeProcedureDataSource(proceduresJson = "{ broken"))

        assertThat(repository.getProcedures(1L)).isEqualTo(Result.Error(NetworkError.PARSE_ERR))
    }
}

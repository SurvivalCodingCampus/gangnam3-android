@file:Suppress("NonAsciiCharacters")

package com.suwonsmartapp.recipeapp.recipe.domain.usecases

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import com.suwonsmartapp.recipeapp.core.domain.DataError
import com.suwonsmartapp.recipeapp.core.domain.Result
import com.suwonsmartapp.recipeapp.core.network.StatusCode
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeProcedureDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeRecipeDataSource
import com.suwonsmartapp.recipeapp.recipe.data.repositories.RemoteProcedureRepository
import com.suwonsmartapp.recipeapp.recipe.data.repositories.RemoteRecipeRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class GetRecipeDetailsUseCaseTest {
    private fun createUseCase(
        recipeStatus: StatusCode = StatusCode.Ok,
        procedureStatus: StatusCode = StatusCode.Ok,
    ) = GetRecipeDetailsUseCase(
        getRecipeUseCase = GetRecipeUseCase(
            RemoteRecipeRepository(FakeRecipeDataSource(statusCode = recipeStatus)),
        ),
        procedureRepository = RemoteProcedureRepository(FakeProcedureDataSource(statusCode = procedureStatus)),
    )

    @Test
    fun `레시피, 재료, 조리 순서를 합쳐서 돌려준다`() = runTest {
        val details = (createUseCase().execute(1L) as Result.Success).data

        assertThat(details.recipe.id).isEqualTo(1L)
        assertThat(details.ingredients.map { it.ingredient.name })
            .containsExactly("Pork", "Onion", "Pepper", "Tomato")
        assertThat(details.procedures.map { it.step }).containsExactly(1, 2, 3, 4)
        assertThat(details.procedures.all { it.recipeId == 1L }).isTrue()
    }

    @Test
    fun `조리 순서가 없는 레시피는 빈 목록을 돌려준다`() = runTest {
        val details = (createUseCase().execute(4L) as Result.Success).data

        assertThat(details.procedures).isEmpty()
    }

    @Test
    fun `없는 레시피 id면 NOT_FOUND를 돌려준다`() = runTest {
        assertThat(createUseCase().execute(-1L)).isEqualTo(Result.Error(DataError.Network.NOT_FOUND))
    }

    @Test
    fun `레시피 조회가 실패하면 에러를 돌려준다`() = runTest {
        val useCase = createUseCase(recipeStatus = StatusCode.InternalServerError)

        assertThat(useCase.execute(1L)).isEqualTo(Result.Error(DataError.Network.SERVER_ERROR))
    }

    @Test
    fun `조리 순서 조회가 실패하면 에러를 돌려준다`() = runTest {
        val useCase = createUseCase(procedureStatus = StatusCode.InternalServerError)

        assertThat(useCase.execute(1L)).isEqualTo(Result.Error(DataError.Network.SERVER_ERROR))
    }
}

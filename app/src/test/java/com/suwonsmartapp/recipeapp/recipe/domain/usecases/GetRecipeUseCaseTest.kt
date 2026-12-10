@file:Suppress("NonAsciiCharacters")

package com.suwonsmartapp.recipeapp.recipe.domain.usecases

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.suwonsmartapp.recipeapp.core.domain.DataError
import com.suwonsmartapp.recipeapp.core.domain.Result
import com.suwonsmartapp.recipeapp.core.network.StatusCode
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeRecipeDataSource
import com.suwonsmartapp.recipeapp.recipe.data.repositories.RemoteRecipeRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class GetRecipeUseCaseTest {
    @Test
    fun `id에 맞는 레시피를 돌려준다`() = runTest {
        val useCase = GetRecipeUseCase(RemoteRecipeRepository(FakeRecipeDataSource()))

        val result = useCase.execute(1L) as Result.Success

        assertThat(result.data.id).isEqualTo(1L)
    }

    @Test
    fun `없는 id면 NOT_FOUND를 돌려준다`() = runTest {
        val useCase = GetRecipeUseCase(RemoteRecipeRepository(FakeRecipeDataSource()))

        assertThat(useCase.execute(-1L)).isEqualTo(Result.Error(DataError.Network.NOT_FOUND))
    }

    @Test
    fun `레시피 조회가 실패하면 에러를 돌려준다`() = runTest {
        val useCase = GetRecipeUseCase(
            RemoteRecipeRepository(FakeRecipeDataSource(statusCode = StatusCode.InternalServerError)),
        )

        assertThat(useCase.execute(1L)).isEqualTo(Result.Error(DataError.Network.SERVER_ERROR))
    }
}

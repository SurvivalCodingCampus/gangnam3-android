@file:Suppress("NonAsciiCharacters")

package com.suwonsmartapp.recipeapp.recipe.domain.usecases

import com.suwonsmartapp.recipeapp.core.network.NetworkError
import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.core.network.StatusCode
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeRecipeDataSource
import com.suwonsmartapp.recipeapp.recipe.data.repositories.RecipeRepositoryImpl
import kotlinx.coroutines.test.runTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class GetRecipeUseCaseTest {
    @Test
    fun `id에 맞는 레시피를 돌려준다`() = runTest {
        val useCase = GetRecipeUseCase(RecipeRepositoryImpl(FakeRecipeDataSource()))

        val result = useCase(1L) as Result.Success

        assertThat(result.value.id).isEqualTo(1L)
    }

    @Test
    fun `없는 id면 NULL_DATA_ERR를 돌려준다`() = runTest {
        val useCase = GetRecipeUseCase(RecipeRepositoryImpl(FakeRecipeDataSource()))

        assertThat(useCase(-1L)).isEqualTo(Result.Error(NetworkError.NULL_DATA_ERR))
    }

    @Test
    fun `레시피 조회가 실패하면 에러를 돌려준다`() = runTest {
        val useCase = GetRecipeUseCase(
            RecipeRepositoryImpl(FakeRecipeDataSource(statusCode = StatusCode.InternalServerError)),
        )

        assertThat(useCase(1L)).isEqualTo(Result.Error(NetworkError.SERVER_ERR))
    }
}

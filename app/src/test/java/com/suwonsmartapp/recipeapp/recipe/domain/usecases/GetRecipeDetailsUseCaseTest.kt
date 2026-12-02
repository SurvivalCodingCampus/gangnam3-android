@file:Suppress("NonAsciiCharacters")

package com.suwonsmartapp.recipeapp.recipe.domain.usecases

import com.suwonsmartapp.recipeapp.core.network.NetworkError
import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.core.network.StatusCode
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeProcedureDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeRecipeDataSource
import com.suwonsmartapp.recipeapp.recipe.data.repositories.ProcedureRepositoryImpl
import com.suwonsmartapp.recipeapp.recipe.data.repositories.RecipeRepositoryImpl
import kotlinx.coroutines.test.runTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class GetRecipeDetailsUseCaseTest {
    private fun createUseCase(
        recipeStatus: StatusCode = StatusCode.Ok,
        procedureStatus: StatusCode = StatusCode.Ok,
    ) = GetRecipeDetailsUseCase(
        getRecipeUseCase = GetRecipeUseCase(
            RecipeRepositoryImpl(FakeRecipeDataSource(statusCode = recipeStatus)),
        ),
        procedureRepository = ProcedureRepositoryImpl(FakeProcedureDataSource(statusCode = procedureStatus)),
    )

    @Test
    fun `레시피, 재료, 조리 순서를 합쳐서 돌려준다`() = runTest {
        val details = (createUseCase()(1L) as Result.Success).value

        assertThat(details.recipe.id).isEqualTo(1L)
        assertThat(details.ingredients.map { it.ingredient.name })
            .containsExactly("Pork", "Onion", "Pepper", "Tomato")
        assertThat(details.procedures.map { it.step }).containsExactly(1, 2, 3, 4)
        assertThat(details.procedures).allMatch { it.recipeId == 1L }
    }

    @Test
    fun `조리 순서가 없는 레시피는 빈 목록을 돌려준다`() = runTest {
        val details = (createUseCase()(4L) as Result.Success).value

        assertThat(details.procedures).isEmpty()
    }

    @Test
    fun `없는 레시피 id면 NULL_DATA_ERR를 돌려준다`() = runTest {
        assertThat(createUseCase()(-1L)).isEqualTo(Result.Error(NetworkError.NULL_DATA_ERR))
    }

    @Test
    fun `레시피 조회가 실패하면 에러를 돌려준다`() = runTest {
        val useCase = createUseCase(recipeStatus = StatusCode.InternalServerError)

        assertThat(useCase(1L)).isEqualTo(Result.Error(NetworkError.SERVER_ERR))
    }

    @Test
    fun `조리 순서 조회가 실패하면 에러를 돌려준다`() = runTest {
        val useCase = createUseCase(procedureStatus = StatusCode.InternalServerError)

        assertThat(useCase(1L)).isEqualTo(Result.Error(NetworkError.SERVER_ERR))
    }
}

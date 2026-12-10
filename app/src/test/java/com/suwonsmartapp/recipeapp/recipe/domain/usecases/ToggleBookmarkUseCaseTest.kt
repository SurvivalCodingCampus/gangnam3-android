@file:Suppress("NonAsciiCharacters")

package com.suwonsmartapp.recipeapp.recipe.domain.usecases

import assertk.assertThat
import assertk.assertions.containsExactlyInAnyOrder
import assertk.assertions.isEqualTo
import com.suwonsmartapp.recipeapp.core.domain.DataError
import com.suwonsmartapp.recipeapp.core.domain.Result
import com.suwonsmartapp.recipeapp.core.network.StatusCode
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeRecipeDataSource
import com.suwonsmartapp.recipeapp.recipe.data.repositories.FakeBookmarkRepository
import com.suwonsmartapp.recipeapp.recipe.data.repositories.RemoteRecipeRepository
import com.suwonsmartapp.recipeapp.recipe.data.repositories.testRecipes
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class ToggleBookmarkUseCaseTest {
    private val repository = FakeBookmarkRepository(testRecipes(1L, 3L))
    private val recipeRepository = RemoteRecipeRepository(FakeRecipeDataSource())
    private val useCase = ToggleBookmarkUseCase(repository, GetRecipeUseCase(recipeRepository))

    @Test
    fun `북마크된 레시피면 해제하고 false를 돌려준다`() = runTest {
        val result = useCase.execute(1L)

        assertThat(result).isEqualTo(Result.Success(false))
        assertThat(repository.getBookmarkIds()).containsExactlyInAnyOrder(3L)
    }

    @Test
    fun `북마크 안 된 레시피면 추가하고 true를 돌려준다`() = runTest {
        val result = useCase.execute(2L)

        assertThat(result).isEqualTo(Result.Success(true))
        assertThat(repository.getBookmarkIds()).containsExactlyInAnyOrder(1L, 2L, 3L)
    }

    @Test
    fun `두 번 토글하면 원래대로 돌아온다`() = runTest {
        useCase.execute(1L)
        useCase.execute(1L)

        assertThat(repository.getBookmarkIds()).containsExactlyInAnyOrder(1L, 3L)
    }

    @Test
    fun `없는 레시피를 추가하면 NOT_FOUND를 돌려주고 저장하지 않는다`() = runTest {
        assertThat(useCase.execute(999L)).isEqualTo(Result.Error(DataError.Network.NOT_FOUND))
        assertThat(repository.getBookmarkIds()).containsExactlyInAnyOrder(1L, 3L)
    }

    @Test
    fun `레시피 조회가 실패하면 에러를 돌려주고 저장하지 않는다`() = runTest {
        val errorUseCase = ToggleBookmarkUseCase(
            repository,
            GetRecipeUseCase(RemoteRecipeRepository(FakeRecipeDataSource(statusCode = StatusCode.InternalServerError))),
        )

        assertThat(errorUseCase.execute(2L)).isEqualTo(Result.Error(DataError.Network.SERVER_ERROR))
        assertThat(repository.getBookmarkIds()).containsExactlyInAnyOrder(1L, 3L)
    }
}

@file:Suppress("NonAsciiCharacters")

package com.suwonsmartapp.recipeapp.recipe.data.repositories

import com.suwonsmartapp.recipeapp.core.network.NetworkError
import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.core.network.StatusCode
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeIngredientDataSource
import kotlinx.coroutines.test.runTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class IngredientRepositoryImplTest {
    @Test
    fun `getIngredients - 전체 재료 9개를 돌려준다`() = runTest {
        val ingredients = (IngredientRepositoryImpl(FakeIngredientDataSource()).getIngredients() as Result.Success).value

        assertThat(ingredients.map { it.id }).containsExactlyElementsOf(1L..9L)
    }

    @Test
    fun `getIngredients - 서버 에러면 SERVER_ERR`() = runTest {
        val repository = IngredientRepositoryImpl(
            FakeIngredientDataSource(statusCode = StatusCode.InternalServerError),
        )

        assertThat(repository.getIngredients()).isEqualTo(Result.Error(NetworkError.SERVER_ERR))
    }
}

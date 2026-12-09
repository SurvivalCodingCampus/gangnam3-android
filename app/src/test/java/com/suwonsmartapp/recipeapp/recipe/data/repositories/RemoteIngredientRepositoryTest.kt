@file:Suppress("NonAsciiCharacters")

package com.suwonsmartapp.recipeapp.recipe.data.repositories

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.suwonsmartapp.recipeapp.core.domain.DataError
import com.suwonsmartapp.recipeapp.core.domain.Result
import com.suwonsmartapp.recipeapp.core.network.StatusCode
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeIngredientDataSource
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class RemoteIngredientRepositoryTest {
    @Test
    fun `getIngredients - 전체 재료 9개를 돌려준다`() = runTest {
        val ingredients = (RemoteIngredientRepository(FakeIngredientDataSource()).getIngredients() as Result.Success).data

        assertThat(ingredients.map { it.id }).isEqualTo((1L..9L).toList())
    }

    @Test
    fun `getIngredients - 서버 에러면 SERVER_ERROR`() = runTest {
        val repository = RemoteIngredientRepository(
            FakeIngredientDataSource(statusCode = StatusCode.InternalServerError),
        )

        assertThat(repository.getIngredients()).isEqualTo(Result.Error(DataError.Network.SERVER_ERROR))
    }
}

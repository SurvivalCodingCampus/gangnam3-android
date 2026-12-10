@file:Suppress("NonAsciiCharacters")

package com.suwonsmartapp.recipeapp.recipe.domain.usecases

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import com.suwonsmartapp.recipeapp.recipe.data.repositories.FakeBookmarkRepository
import com.suwonsmartapp.recipeapp.recipe.data.repositories.testRecipes
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class GetSavedRecipesUseCaseTest {
    @Test
    fun `저장된 레시피를 돌려준다`() = runTest {
        val useCase = GetSavedRecipesUseCase(FakeBookmarkRepository(testRecipes(2L, 4L)))

        val recipes = useCase.execute().first()

        assertThat(recipes.map { it.id }).containsExactly(2L, 4L)
    }

    @Test
    fun `북마크가 없으면 빈 목록이다`() = runTest {
        val useCase = GetSavedRecipesUseCase(FakeBookmarkRepository())

        assertThat(useCase.execute().first()).isEmpty()
    }

    @Test
    fun `북마크가 추가되면 새 목록이 온다`() = runTest {
        val repository = FakeBookmarkRepository()
        val useCase = GetSavedRecipesUseCase(repository)

        repository.addBookmark(testRecipes(1L).single())

        assertThat(useCase.execute().first().map { it.id }).containsExactly(1L)
    }
}

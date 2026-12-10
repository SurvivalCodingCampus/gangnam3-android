package com.suwonsmartapp.recipeapp.recipe.data.repositories

import assertk.assertThat
import assertk.assertions.hasSize
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import com.suwonsmartapp.recipeapp.core.domain.DataError
import com.suwonsmartapp.recipeapp.core.domain.Result
import com.suwonsmartapp.recipeapp.core.network.StatusCode
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeRecipeDataSource
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Recipe
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.RecipeRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class RemoteRecipeRepositoryTest {
    private val repository: RecipeRepository = RemoteRecipeRepository(FakeRecipeDataSource())

    private suspend fun getAllRecipes(): List<Recipe> =
        (repository.getRecipes() as Result.Success).data

    @Test
    fun `getRecipes - 전체 레시피 10개를 반환한다`() = runTest {
        val recipes = getAllRecipes()

        assertThat(recipes).hasSize(10)
        assertThat(recipes.map { it.id }).isEqualTo((1L..10L).toList())
    }

    @Test
    fun `getRecipes - 첫 번째 레시피 필드가 JSON과 일치한다`() = runTest {
        val recipe = getAllRecipes().first()

        assertThat(recipe.id).isEqualTo(1L)
        assertThat(recipe.category).isEqualTo("Indian")
        assertThat(recipe.name).isEqualTo("Traditional spare ribs baked")
        assertThat(recipe.image)
            .isEqualTo("https://cdn.pixabay.com/photo/2017/11/10/15/04/steak-2936531_1280.jpg")
        assertThat(recipe.chef).isEqualTo("Chef John")
        assertThat(recipe.time).isEqualTo("20 min")
        assertThat(recipe.rating).isEqualTo(4.0)

        assertThat(recipe.ingredients).hasSize(4)
        val first = recipe.ingredients.first()
        assertThat(first.ingredient.id).isEqualTo(3L)
        assertThat(first.ingredient.name).isEqualTo("Pork")
        assertThat(first.amount).isEqualTo(500)
    }

    @Test
    fun `getRecipes - 재료가 없는 레시피는 빈 리스트로 파싱된다`() = runTest {
        val recipe = getAllRecipes().first { it.id == 4L }

        assertThat(recipe.name).isEqualTo("Ttekbokki")
        assertThat(recipe.ingredients).isEmpty()
    }

    @Test
    fun `getRecipes - JSON이 깨지면 SERIALIZATION을 반환한다`() = runTest {
        val brokenRepository = RemoteRecipeRepository(FakeRecipeDataSource(recipesJson = "{ broken json"))

        assertThat(brokenRepository.getRecipes()).isEqualTo(Result.Error(DataError.Network.SERIALIZATION))
    }

    @Test
    fun `getRecipes - 5xx 응답이면 SERVER_ERROR를 반환한다`() = runTest {
        val serverErrorRepository = RemoteRecipeRepository(FakeRecipeDataSource(statusCode = StatusCode.InternalServerError))

        assertThat(serverErrorRepository.getRecipes()).isEqualTo(Result.Error(DataError.Network.SERVER_ERROR))
    }

    @Test
    fun `getRecipes - 404 응답이면 NOT_FOUND를 반환한다`() = runTest {
        val clientErrorRepository = RemoteRecipeRepository(FakeRecipeDataSource(statusCode = StatusCode.NotFound))

        assertThat(clientErrorRepository.getRecipes()).isEqualTo(Result.Error(DataError.Network.NOT_FOUND))
    }
}

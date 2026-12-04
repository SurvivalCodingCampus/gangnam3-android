package com.suwonsmartapp.recipeapp.presentation.saved_recipes

import com.suwonsmartapp.recipeapp.MainDispatcherRule
import com.suwonsmartapp.recipeapp.data.repository.BookmarkRepositoryImpl
import com.suwonsmartapp.recipeapp.domain.model.Recipe
import com.suwonsmartapp.recipeapp.domain.model.RecipeCategory
import com.suwonsmartapp.recipeapp.domain.model.UserSummary
import com.suwonsmartapp.recipeapp.domain.repository.BookmarkRepository
import com.suwonsmartapp.recipeapp.domain.repository.RecipeRepository
import com.suwonsmartapp.recipeapp.domain.use_case.GetSavedRecipesUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SavedRecipesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class FakeRecipeRepository(
        private val recipes: List<Recipe>,
    ) : RecipeRepository {
        override suspend fun getRecipes(): List<Recipe> = recipes
    }

    private fun recipe(id: String) = Recipe(
        id = id,
        title = "Recipe $id",
        imageUrl = "",
        videoUrl = "",
        chef = UserSummary(
            id = "chef",
            name = "Chef John",
            profileImageUrl = "",
            location = "",
        ),
        category = RecipeCategory.INDIAN,
        reviewCount = 0,
        cookingTimeMinutes = 20,
        createAt = 0L,
        rating = 4.0,
    )

    private val recipes = listOf(recipe("1"), recipe("2"), recipe("3"))

    // 기본값 : 레시피 3개가 모두 북마크된 상태
    private fun savedRecipesViewModel(
        recipes: List<Recipe> = this.recipes,
        bookmarkRepository: BookmarkRepository = BookmarkRepositoryImpl(setOf("1", "2", "3")),
    ) = SavedRecipesViewModel(
        getSavedRecipesUseCase = GetSavedRecipesUseCase(FakeRecipeRepository(recipes)),
        bookmarkRepository = bookmarkRepository,
    )

    @Test
    fun `데이터 로드 전에는 빈 목록이다`() = runTest {
        val viewModel = savedRecipesViewModel()

        // init 의 코루틴이 아직 실행되기 전
        assertTrue(viewModel.state.value.recipes.isEmpty())
    }

    @Test
    fun `init 블록에서 레시피를 로드한다`() = runTest {
        val viewModel = savedRecipesViewModel()

        // load -> launch 가 비동기로 돌아서 기다려주는 기능
        advanceUntilIdle()

        val uiState = viewModel.state.value
        assertEquals(recipes, uiState.recipes)
        assertFalse(uiState.isLoading)
    }

    @Test
    fun `레시피가 없으면 빈 목록이다`() = runTest {
        val viewModel = savedRecipesViewModel(recipes = emptyList())

        // load -> launch 가 비동기로 돌아서 기다려주는 기능
        advanceUntilIdle()

        assertTrue(viewModel.state.value.recipes.isEmpty())
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `북마크를 해제하면 목록에서 제거된다`() = runTest {
        val viewModel = savedRecipesViewModel()
        // load -> launch 가 비동기로 돌아서 기다려주는 기능
        advanceUntilIdle()

        viewModel.removeRecipe("2")
        advanceUntilIdle()

        assertEquals(listOf("1", "3"), viewModel.state.value.recipes.map { it.id })
    }

    @Test
    fun `북마크한 레시피만 표시한다`() = runTest {
        val viewModel = savedRecipesViewModel(
            bookmarkRepository = BookmarkRepositoryImpl(setOf("2")),
        )
        advanceUntilIdle()

        assertEquals(listOf("2"), viewModel.state.value.recipes.map { it.id })
    }

    @Test
    fun `다른 화면에서 북마크하면 목록에 추가된다`() = runTest {
        val bookmarkRepository = BookmarkRepositoryImpl()
        val viewModel = savedRecipesViewModel(bookmarkRepository = bookmarkRepository)
        advanceUntilIdle()
        assertTrue(viewModel.state.value.recipes.isEmpty())

        // Home, Search 화면의 북마크 버튼이 하는 일
        bookmarkRepository.toggle("3")
        advanceUntilIdle()

        assertEquals(listOf("3"), viewModel.state.value.recipes.map { it.id })
    }
}

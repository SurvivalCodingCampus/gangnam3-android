@file:Suppress("NonAsciiCharacters")

package com.suwonsmartapp.recipeapp.recipe.presentation.saved_recipes

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.doesNotContain
import assertk.assertions.isEqualTo
import com.suwonsmartapp.recipeapp.R
import com.suwonsmartapp.recipeapp.core.presentation.util.UiText
import com.suwonsmartapp.recipeapp.core.testing.MainDispatcherExtension
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeRecipeDataSource
import com.suwonsmartapp.recipeapp.recipe.data.repositories.FakeBookmarkRepository
import com.suwonsmartapp.recipeapp.recipe.data.repositories.RemoteRecipeRepository
import com.suwonsmartapp.recipeapp.recipe.data.repositories.testRecipes
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.GetRecipeUseCase
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.GetSavedRecipesUseCase
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.ToggleBookmarkUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

@OptIn(ExperimentalCoroutinesApi::class)
class SavedRecipesViewModelTest {
    // 북마크 1, 3, 5가 저장된 상태로 시작
    private val bookmarkRepository = FakeBookmarkRepository(testRecipes(1L, 3L, 5L))

    // advanceUntilIdle()로 코루틴 진행을 직접 조절하려고 StandardTestDispatcher 사용
    @RegisterExtension
    val mainDispatcherExtension = MainDispatcherExtension(StandardTestDispatcher())

    private fun createViewModel(
        bookmarkRepository: FakeBookmarkRepository = this.bookmarkRepository,
    ) = SavedRecipesViewModel(
        getSavedRecipesUseCase = GetSavedRecipesUseCase(bookmarkRepository),
        toggleBookmarkUseCase = ToggleBookmarkUseCase(
            bookmarkRepository,
            GetRecipeUseCase(RemoteRecipeRepository(FakeRecipeDataSource())),
        ),
    )

    // ViewModel을 만들고 첫 목록이 들어올 때까지 진행
    private fun TestScope.loadedViewModel(
        bookmarkRepository: FakeBookmarkRepository = this@SavedRecipesViewModelTest.bookmarkRepository,
    ): SavedRecipesViewModel {
        val viewModel = createViewModel(bookmarkRepository)
        advanceUntilIdle()
        return viewModel
    }

    private fun SavedRecipesViewModel.success() =
        state.value.result as SavedRecipesResult.Success

    @Test
    fun `생성 직후에는 Loading 상태다`() = runTest {
        val viewModel = createViewModel()

        assertThat(viewModel.state.value.result).isEqualTo(SavedRecipesResult.Loading)
    }

    @Test
    fun `생성되면 북마크한 레시피 3개를 불러온다`() = runTest {
        val viewModel = loadedViewModel()

        assertThat(viewModel.success().recipes.map { it.id }).containsExactly(1L, 3L, 5L)
    }

    @Test
    fun `첫 번째 레시피 이름이 맞다`() = runTest {
        val viewModel = loadedViewModel()

        assertThat(viewModel.success().recipes.first().name)
            .isEqualTo("Traditional spare ribs baked")
    }

    @Test
    fun `북마크를 누르면 목록에서 바로 빠진다`() = runTest {
        val viewModel = loadedViewModel()

        viewModel.onAction(SavedRecipesAction.OnBookmarkClick(1L))
        advanceUntilIdle()

        assertThat(viewModel.success().recipes.map { it.id }).containsExactly(3L, 5L)
        assertThat(bookmarkRepository.getBookmarkIds()).doesNotContain(1L)
    }

    @Test
    fun `다른 곳에서 북마크가 추가되면 목록이 자동으로 갱신된다`() = runTest {
        val viewModel = loadedViewModel()

        bookmarkRepository.addBookmark(testRecipes(2L).single())
        advanceUntilIdle()

        assertThat(viewModel.success().recipes.map { it.id }).containsExactly(1L, 3L, 5L, 2L)
    }

    @Test
    fun `레시피를 누르면 상세 이동 이벤트가 발생한다`() = runTest {
        val viewModel = loadedViewModel()

        viewModel.events.test {
            viewModel.onAction(SavedRecipesAction.OnRecipeClick(3L))

            assertThat(awaitItem()).isEqualTo(SavedRecipesEvent.NavigateToRecipeDetail(3L))
        }
    }

    @Test
    fun `목록 끝까지 스크롤하면 마지막 레시피 스낵바 이벤트가 온다`() = runTest {
        val viewModel = loadedViewModel()

        viewModel.events.test {
            viewModel.onAction(SavedRecipesAction.OnScrolledToEnd)

            assertThat(awaitItem()).isEqualTo(SavedRecipesEvent.ShowLastRecipeMessage)
        }
    }

    @Test
    fun `목록을 불러오다 에러가 나면 Error 상태가 된다`() = runTest {
        val viewModel = loadedViewModel(bookmarkRepository = FakeBookmarkRepository(isBroken = true))

        assertThat(viewModel.state.value.result)
            .isEqualTo(SavedRecipesResult.Error(UiText.StringResource(R.string.saved_recipes_load_failed)))
    }
}

@file:Suppress("NonAsciiCharacters")

package com.suwonsmartapp.recipeapp.recipe.presentation.saved_recipes

import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeRecipeDataSource
import com.suwonsmartapp.recipeapp.recipe.data.repositories.FakeBookmarkRepository
import com.suwonsmartapp.recipeapp.recipe.data.repositories.RecipeRepositoryImpl
import com.suwonsmartapp.recipeapp.recipe.data.repositories.testRecipes
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.GetSavedRecipesUseCase
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.ToggleBookmarkUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SavedRecipesScreenViewModelTest {
    // 북마크 1, 3, 5가 저장된 상태로 시작
    private val bookmarkRepository = FakeBookmarkRepository(testRecipes(1L, 3L, 5L))

    @BeforeEach
    fun setUp() {
        // advanceUntilIdle()로 코루틴 진행을 직접 조절하려고 StandardTestDispatcher 사용
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(
        bookmarkRepository: FakeBookmarkRepository = this.bookmarkRepository,
    ) = SavedRecipesScreenViewModel(
        getSavedRecipesUseCase = GetSavedRecipesUseCase(bookmarkRepository),
        toggleBookmarkUseCase = ToggleBookmarkUseCase(bookmarkRepository, RecipeRepositoryImpl(FakeRecipeDataSource())),
    )

    // ViewModel을 만들고 첫 목록이 들어올 때까지 진행
    private fun TestScope.loadedViewModel(
        bookmarkRepository: FakeBookmarkRepository = this@SavedRecipesScreenViewModelTest.bookmarkRepository,
    ): SavedRecipesScreenViewModel {
        val viewModel = createViewModel(bookmarkRepository)
        advanceUntilIdle()
        return viewModel
    }

    // event는 SharedFlow라 emit 전에 미리 구독해둬야 받을 수 있음
    // backgroundScope: 테스트가 끝나면 자동으로 수집 취소
    private fun TestScope.collectEvents(
        viewModel: SavedRecipesScreenViewModel,
    ): List<SavedRecipesEvent> {
        val events = mutableListOf<SavedRecipesEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.event.toList(events)
        }
        return events
    }

    private fun SavedRecipesScreenViewModel.success() =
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

        viewModel.onAction(SavedRecipesAction.BookmarkClick(1L))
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
        val events = collectEvents(viewModel)

        viewModel.onAction(SavedRecipesAction.RecipeClick(3L))
        advanceUntilIdle()

        assertThat(events).containsExactly(SavedRecipesEvent.NavigateToRecipeDetail(3L))
    }

    @Test
    fun `목록을 불러오다 에러가 나면 Error 상태가 된다`() = runTest {
        val viewModel = loadedViewModel(bookmarkRepository = FakeBookmarkRepository(isBroken = true))

        assertThat(viewModel.state.value.result)
            .isEqualTo(SavedRecipesResult.Error("저장된 레시피를 불러오지 못했어요"))
    }
}

@file:Suppress("NonAsciiCharacters")

package com.suwonsmartapp.recipeapp.recipe.presentation.home

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.hasSize
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.suwonsmartapp.recipeapp.R
import com.suwonsmartapp.recipeapp.core.network.StatusCode
import com.suwonsmartapp.recipeapp.core.presentation.util.UiText
import com.suwonsmartapp.recipeapp.core.testing.MainDispatcherExtension
import com.suwonsmartapp.recipeapp.profile.data.datasources.FakeUserDataSource
import com.suwonsmartapp.recipeapp.profile.data.repositories.RemoteUserRepository
import com.suwonsmartapp.recipeapp.recipe.data.repositories.FakeBookmarkRepository
import com.suwonsmartapp.recipeapp.recipe.data.repositories.testRecipes
import com.suwonsmartapp.recipeapp.recipe.presentation.model.FilterCategory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    // 북마크 1(Indian), 3(Chinese), 5(American)가 저장된 상태로 시작
    private val bookmarkRepository = FakeBookmarkRepository(testRecipes(1L, 3L, 5L))
    private val userRepository = RemoteUserRepository(FakeUserDataSource())

    // advanceUntilIdle()로 코루틴 진행을 직접 조절하려고 StandardTestDispatcher 사용
    @RegisterExtension
    val mainDispatcherExtension = MainDispatcherExtension(StandardTestDispatcher())

    // ViewModel을 만들고 로딩이 끝날 때까지 시간을 넘김
    // this@HomeViewModelTest.bookmarkRepository HomeViewModelTest의 변수 명시
    private fun TestScope.loadedViewModel(
        bookmarkRepository: FakeBookmarkRepository = this@HomeViewModelTest.bookmarkRepository,
        userRepository: RemoteUserRepository = this@HomeViewModelTest.userRepository,
    ): HomeViewModel {
        val viewModel = HomeViewModel(bookmarkRepository, userRepository)
        // 가상 시간을 필요한 만큼 앞으로 진행시키며 예약된 모든 코루틴 작업이 남지 않을 때까지 실행
        advanceUntilIdle()
        return viewModel
    }

    private fun HomeViewModel.success() =
        state.value.result as HomeResult.Success

    @Test
    fun `생성 직후에는 Loading 상태이고 카테고리는 ALL이다`() = runTest {
        val viewModel = HomeViewModel(bookmarkRepository, userRepository)

        assertThat(viewModel.state.value.result).isEqualTo(HomeResult.Loading)
        assertThat(viewModel.state.value.selectedCategory).isEqualTo(FilterCategory.ALL)
        assertThat(viewModel.state.value.user).isNull()
    }

    @Test
    fun `생성되면 유저 정보를 불러온다`() = runTest {
        val viewModel = loadedViewModel()

        assertThat(viewModel.state.value.user?.name).isEqualTo("Jega")
    }

    @Test
    fun `ALL이면 북마크한 레시피 전체 3개를 불러온다`() = runTest {
        val viewModel = loadedViewModel()

        assertThat(viewModel.success().recipes.map { it.id }).containsExactly(1L, 3L, 5L)
    }

    @Test
    fun `카테고리를 선택하면 상태에 반영된다`() = runTest {
        val viewModel = loadedViewModel()

        viewModel.onAction(HomeAction.OnCategorySelect(FilterCategory.CHINESE))

        assertThat(viewModel.state.value.selectedCategory).isEqualTo(FilterCategory.CHINESE)
    }

    @Test
    fun `Chinese를 선택하면 Chinese 레시피만 불러온다`() = runTest {
        val viewModel = loadedViewModel()

        viewModel.onAction(HomeAction.OnCategorySelect(FilterCategory.CHINESE))
        advanceUntilIdle()

        val recipes = viewModel.success().recipes
        assertThat(recipes).hasSize(1)
        assertThat(recipes.first().name).isEqualTo("Spicy fried rice mix chicken bali")
    }

    @Test
    fun `북마크한 레시피가 없는 카테고리면 빈 목록이다`() = runTest {
        val viewModel = loadedViewModel()

        viewModel.onAction(HomeAction.OnCategorySelect(FilterCategory.DINNER))
        advanceUntilIdle()

        assertThat(viewModel.success().recipes).isEmpty()
    }

    @Test
    fun `다시 ALL을 선택하면 전체 레시피를 불러온다`() = runTest {
        val viewModel = loadedViewModel()

        viewModel.onAction(HomeAction.OnCategorySelect(FilterCategory.CHINESE))
        advanceUntilIdle()
        viewModel.onAction(HomeAction.OnCategorySelect(FilterCategory.ALL))
        advanceUntilIdle()

        assertThat(viewModel.success().recipes).hasSize(3)
    }

    @Test
    fun `로딩 중에 카테고리를 바꾸면 마지막 카테고리 결과만 남는다`() = runTest {
        val viewModel = HomeViewModel(bookmarkRepository, userRepository)

        // 첫 로딩(ALL)이 끝나기 전에 바로 바꿈 → collectLatest가 이전 요청을 취소
        viewModel.onAction(HomeAction.OnCategorySelect(FilterCategory.CHINESE))
        advanceUntilIdle()

        assertThat(viewModel.success().recipes.map { it.id }).containsExactly(3L)
    }

    @Test
    fun `북마크를 누르면 해제 목록에 추가된다`() = runTest {
        val viewModel = loadedViewModel()
        val target = viewModel.success().recipes.first()

        viewModel.onAction(HomeAction.OnBookmarkClick(target.id))

        assertThat(viewModel.success().recipes).hasSize(3)
        assertThat(viewModel.state.value.unbookmarkedIds).isEqualTo(setOf(target.id))
    }

    @Test
    fun `북마크를 두 번 누르면 다시 활성화된다`() = runTest {
        val viewModel = loadedViewModel()
        val target = viewModel.success().recipes.first()

        viewModel.onAction(HomeAction.OnBookmarkClick(target.id))
        viewModel.onAction(HomeAction.OnBookmarkClick(target.id))

        assertThat(viewModel.state.value.unbookmarkedIds).isEmpty()
    }

    @Test
    fun `카테고리를 바꿔도 해제한 북마크는 유지된다`() = runTest {
        val viewModel = loadedViewModel()
        val target = viewModel.success().recipes.first()

        viewModel.onAction(HomeAction.OnBookmarkClick(target.id))
        viewModel.onAction(HomeAction.OnCategorySelect(FilterCategory.CHINESE))
        advanceUntilIdle()

        assertThat(viewModel.state.value.unbookmarkedIds).isEqualTo(setOf(target.id))
    }

    @Test
    fun `북마크를 불러오다 에러가 나면 Error 상태가 된다`() = runTest {
        val viewModel = loadedViewModel(bookmarkRepository = FakeBookmarkRepository(isBroken = true))

        assertThat(viewModel.state.value.result).isEqualTo(HomeResult.Error(UiText.StringResource(R.string.home_bookmark_load_failed)))
    }

    @Test
    fun `북마크가 추가되면 선택한 카테고리 목록이 자동으로 갱신된다`() = runTest {
        val viewModel = loadedViewModel()
        viewModel.onAction(HomeAction.OnCategorySelect(FilterCategory.CHINESE))
        advanceUntilIdle()

        // 레시피 2는 Asian이라 Chinese 목록에는 안 나와야 함
        bookmarkRepository.addBookmark(testRecipes(2L).single())
        advanceUntilIdle()

        assertThat(viewModel.success().recipes.map { it.id }).containsExactly(3L)
    }

    @Test
    fun `유저 Repository가 실패하면 user는 null이고 레시피는 정상으로 불러온다`() = runTest {
        val errorRepository = RemoteUserRepository(
            FakeUserDataSource(statusCode = StatusCode.NotFound)
        )
        val viewModel = loadedViewModel(userRepository = errorRepository)

        assertThat(viewModel.state.value.user).isNull()
        assertThat(viewModel.success().recipes).hasSize(3)
    }

    @Test
    fun `검색창을 누르면 검색 화면 이동 이벤트가 온다`() = runTest {
        val viewModel = loadedViewModel()

        viewModel.events.test {
            viewModel.onAction(HomeAction.OnSearchClick)

            assertThat(awaitItem()).isEqualTo(HomeEvent.NavigateToSearch)
        }
    }
}

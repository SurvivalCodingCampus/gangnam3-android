@file:Suppress("NonAsciiCharacters")

package com.suwonsmartapp.recipeapp.recipe.presentation.search_recipes

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.hasSize
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isInstanceOf
import assertk.assertions.isTrue
import com.suwonsmartapp.recipeapp.R
import com.suwonsmartapp.recipeapp.core.network.StatusCode
import com.suwonsmartapp.recipeapp.core.presentation.util.UiText
import com.suwonsmartapp.recipeapp.core.testing.MainDispatcherExtension
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeRecipeDataSource
import com.suwonsmartapp.recipeapp.recipe.data.repositories.RemoteRecipeRepository
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Recipe
import com.suwonsmartapp.recipeapp.recipe.presentation.model.FilterCategory
import com.suwonsmartapp.recipeapp.recipe.presentation.model.FilterRate
import com.suwonsmartapp.recipeapp.recipe.presentation.model.FilterTime
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

@OptIn(ExperimentalCoroutinesApi::class)
class SearchRecipesViewModelTest {
    private val repository = RemoteRecipeRepository(FakeRecipeDataSource())

    // debounce(0.5초), Repository delay(1초)를 직접 시간 조절하려고 StandardTestDispatcher 사용
    // runTest도 같은 시계를 써서 advanceUntilIdle()로 시간을 넘길 수 있음
    @RegisterExtension
    val mainDispatcherExtension = MainDispatcherExtension(StandardTestDispatcher())

    @Test
    fun `생성 직후에는 로딩 중이다`() = runTest {
        val viewModel = SearchRecipesViewModel(repository)

        assertThat(viewModel.state.value.result).isEqualTo(SearchResult.Loading)
    }

    @Test
    fun `조건이 없으면 전체 레시피 10개를 불러온다`() = runTest {
        val viewModel = SearchRecipesViewModel(repository)
        advanceUntilIdle()

        assertThat(viewModel.state.value.recipes()).hasSize(10)
    }

    @Test
    fun `검색어를 바꾸면 state의 query가 바로 바뀐다`() = runTest {
        val viewModel = SearchRecipesViewModel(repository)

        viewModel.onAction(SearchRecipesAction.OnQueryChange("chicken"))

        assertThat(viewModel.state.value.query).isEqualTo("chicken")
    }

    @Test
    fun `검색어로 이름이 포함된 레시피만 불러온다`() = runTest {
        val viewModel = SearchRecipesViewModel(repository)
        advanceUntilIdle()

        viewModel.onAction(SearchRecipesAction.OnQueryChange("chicken"))
        advanceUntilIdle()

        assertThat(viewModel.state.value.recipes().map { it.name })
            .containsExactly(
                "Spice roasted chicken with flavored rice",
                "Spicy fried rice mix chicken bali",
            )
    }

    @Test
    fun `검색어 앞뒤 공백은 무시한다`() = runTest {
        val viewModel = SearchRecipesViewModel(repository)
        advanceUntilIdle()

        viewModel.onAction(SearchRecipesAction.OnQueryChange("  chicken  "))
        advanceUntilIdle()

        assertThat(viewModel.state.value.recipes()).hasSize(2)
    }

    @Test
    fun `검색어 입력 후 0_5초 전에는 검색하지 않는다`() = runTest {
        val viewModel = SearchRecipesViewModel(repository)
        advanceUntilIdle()

        viewModel.onAction(SearchRecipesAction.OnQueryChange("chicken"))
        advanceTimeBy(400.milliseconds)

        // 아직 debounce 대기 중이라 이전 결과 그대로
        assertThat(viewModel.state.value.recipes()).hasSize(10)
    }

    @Test
    fun `빠르게 여러 번 입력하면 마지막 검색어로만 검색한다`() = runTest {
        val viewModel = SearchRecipesViewModel(repository)
        advanceUntilIdle()

        viewModel.onAction(SearchRecipesAction.OnQueryChange("s"))
        advanceTimeBy(300.milliseconds)
        viewModel.onAction(SearchRecipesAction.OnQueryChange("sushi"))
        advanceUntilIdle()

        assertThat(viewModel.state.value.recipes().map { it.name })
            .containsExactly("Sushi Platter")
    }

    @Test
    fun `카테고리 필터를 고르면 해당 카테고리만 불러온다`() = runTest {
        val viewModel = SearchRecipesViewModel(repository)
        advanceUntilIdle()

        viewModel.onAction(SearchRecipesAction.OnFilterApply(time = FilterTime.ALL, minRate = null, category = FilterCategory.CHINESE))
        advanceUntilIdle()

        val recipes = viewModel.state.value.recipes()
        assertThat(recipes).hasSize(1)
        assertThat(recipes.all { it.category == "Chinese" }).isTrue()
    }

    @Test
    fun `별점 필터 5를 고르면 5점 레시피만 불러온다`() = runTest {
        val viewModel = SearchRecipesViewModel(repository)
        advanceUntilIdle()

        viewModel.onAction(SearchRecipesAction.OnFilterApply(time = FilterTime.ALL, minRate = FilterRate.FIVE, category = FilterCategory.ALL))
        advanceUntilIdle()

        val recipes = viewModel.state.value.recipes()
        assertThat(recipes).hasSize(2)
        assertThat(recipes.all { it.rating == 5.0 }).isTrue()
    }

    @Test
    fun `Newest를 고르면 최신순(id 내림차순)으로 정렬된다`() = runTest {
        val viewModel = SearchRecipesViewModel(repository)
        advanceUntilIdle()

        viewModel.onAction(SearchRecipesAction.OnFilterApply(time = FilterTime.NEWEST, minRate = null, category = FilterCategory.ALL))
        advanceUntilIdle()

        assertThat(viewModel.state.value.recipes().map { it.id })
            .isEqualTo((10L downTo 1L).toList())
    }

    @Test
    fun `검색어와 필터를 같이 쓰면 둘 다 만족하는 레시피만 불러온다`() = runTest {
        val viewModel = SearchRecipesViewModel(repository)
        advanceUntilIdle()

        viewModel.onAction(SearchRecipesAction.OnQueryChange("rice"))
        viewModel.onAction(SearchRecipesAction.OnFilterApply(time = FilterTime.ALL, minRate = null, category = FilterCategory.CHINESE))
        advanceUntilIdle()

        assertThat(viewModel.state.value.recipes().map { it.name })
            .containsExactly("Spicy fried rice mix chicken bali")
    }

    @Test
    fun `필터를 바꿔도 검색어는 유지된다`() = runTest {
        val viewModel = SearchRecipesViewModel(repository)
        advanceUntilIdle()

        viewModel.onAction(SearchRecipesAction.OnQueryChange("chicken"))
        viewModel.onAction(SearchRecipesAction.OnFilterApply(time = FilterTime.ALL, minRate = null, category = FilterCategory.CHINESE))
        advanceUntilIdle()

        val state = viewModel.state.value
        assertThat(state.query).isEqualTo("chicken")
        assertThat(state.filter).isEqualTo(FilterSearchState(category = FilterCategory.CHINESE))
    }

    @Test
    fun `Repository가 실패하면 에러 메시지가 들어간다`() = runTest {
        val errorRepository = RemoteRecipeRepository(
            FakeRecipeDataSource(statusCode = StatusCode.InternalServerError)
        )
        val viewModel = SearchRecipesViewModel(errorRepository)
        advanceUntilIdle()

        assertThat(viewModel.state.value.result).isEqualTo(SearchResult.Error(UiText.StringResource(R.string.error_server)))
    }

    @Test
    fun `필터 버튼을 누르면 하단 시트가 열리고, 닫으면 닫힌다`() = runTest {
        val viewModel = SearchRecipesViewModel(repository)

        viewModel.onAction(SearchRecipesAction.OnFilterClick)
        assertThat(viewModel.state.value.isFilterSheetVisible).isTrue()

        viewModel.onAction(SearchRecipesAction.OnFilterDismiss)
        assertThat(viewModel.state.value.isFilterSheetVisible).isFalse()
    }

    @Test
    fun `필터를 적용하면 하단 시트가 닫힌다`() = runTest {
        val viewModel = SearchRecipesViewModel(repository)

        viewModel.onAction(SearchRecipesAction.OnFilterClick)
        viewModel.onAction(SearchRecipesAction.OnFilterApply(time = FilterTime.ALL, minRate = null, category = FilterCategory.CHINESE))

        assertThat(viewModel.state.value.isFilterSheetVisible).isFalse()
    }

    @Test
    fun `필터를 적용하면 적용 스낵바 이벤트가 발생한다`() = runTest {
        val viewModel = SearchRecipesViewModel(repository)

        viewModel.events.test {
            viewModel.onAction(SearchRecipesAction.OnFilterApply(time = FilterTime.ALL, minRate = null, category = FilterCategory.CHINESE))

            assertThat(awaitItem()).isEqualTo(SearchRecipesEvent.ShowFilterAppliedMessage)
        }
    }

    @Test
    fun `필터 시트를 닫으면 취소 스낵바 이벤트가 발생한다`() = runTest {
        val viewModel = SearchRecipesViewModel(repository)

        viewModel.events.test {
            viewModel.onAction(SearchRecipesAction.OnFilterClick)
            viewModel.onAction(SearchRecipesAction.OnFilterDismiss)

            assertThat(awaitItem()).isEqualTo(SearchRecipesEvent.ShowFilterCanceledMessage)
        }
    }

    @Test
    fun `필터 시트를 열기만 하면 스낵바 이벤트가 없다`() = runTest {
        val viewModel = SearchRecipesViewModel(repository)

        viewModel.events.test {
            viewModel.onAction(SearchRecipesAction.OnFilterClick)

            advanceUntilIdle()
            expectNoEvents()
        }
    }

    @Test
    fun `뒤로가기를 누르면 뒤로 이동 이벤트가 발생한다`() = runTest {
        val viewModel = SearchRecipesViewModel(repository)

        viewModel.events.test {
            viewModel.onAction(SearchRecipesAction.OnBackClick)

            assertThat(awaitItem()).isEqualTo(SearchRecipesEvent.NavigateBack)
        }
    }

    // Success일 때 레시피 목록을 꺼냄 (Success가 아니면 테스트 실패)
    private fun SearchRecipesState.recipes(): List<Recipe> {
        assertThat(result).isInstanceOf<SearchResult.Success>()
        return (result as SearchResult.Success).recipes
    }
}

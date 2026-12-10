@file:Suppress("NonAsciiCharacters")

package com.suwonsmartapp.recipeapp.recipe.presentation.recipe_detail

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import com.suwonsmartapp.recipeapp.R
import com.suwonsmartapp.recipeapp.core.network.StatusCode
import com.suwonsmartapp.recipeapp.core.presentation.util.UiText
import com.suwonsmartapp.recipeapp.core.testing.MainDispatcherExtension
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeProcedureDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeRecipeDataSource
import com.suwonsmartapp.recipeapp.recipe.data.repositories.RemoteProcedureRepository
import com.suwonsmartapp.recipeapp.recipe.data.repositories.RemoteRecipeRepository
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.ProcedureRepository
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.RecipeRepository
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.GetRecipeDetailsUseCase
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.GetRecipeUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

@OptIn(ExperimentalCoroutinesApi::class)
class RecipeDetailViewModelTest {
    private val recipeRepository = RemoteRecipeRepository(FakeRecipeDataSource())
    private val procedureRepository = RemoteProcedureRepository(FakeProcedureDataSource())

    // Repository의 delay(1초)를 advanceUntilIdle()로 넘기려고 StandardTestDispatcher 사용
    @RegisterExtension
    val mainDispatcherExtension = MainDispatcherExtension(StandardTestDispatcher())

    private fun createViewModel(
        recipeId: Long = 1L,
        recipeRepository: RecipeRepository = this.recipeRepository,
        procedureRepository: ProcedureRepository = this.procedureRepository,
    ) = RecipeDetailViewModel(
        recipeId = recipeId,
        getRecipeDetailsUseCase = GetRecipeDetailsUseCase(
            getRecipeUseCase = GetRecipeUseCase(recipeRepository),
            procedureRepository = procedureRepository,
        ),
    )

    // ViewModel을 만들고 로딩이 끝날 때까지 시간을 넘김
    private fun TestScope.loadedViewModel(
        recipeId: Long = 1L,
        recipeRepository: RecipeRepository = this@RecipeDetailViewModelTest.recipeRepository,
        procedureRepository: ProcedureRepository = this@RecipeDetailViewModelTest.procedureRepository,
    ): RecipeDetailViewModel {
        val viewModel = createViewModel(recipeId, recipeRepository, procedureRepository)
        advanceUntilIdle()
        return viewModel
    }

    private fun RecipeDetailViewModel.success() =
        state.value as RecipeDetailState.Success

    @Test
    fun `생성 직후에는 Loading 상태다`() = runTest {
        val viewModel = createViewModel()

        assertThat(viewModel.state.value).isEqualTo(RecipeDetailState.Loading)
    }

    @Test
    fun `생성되면 recipeId에 맞는 레시피를 불러온다`() = runTest {
        val viewModel = loadedViewModel(recipeId = 1L)

        val recipe = viewModel.success().details.recipe
        assertThat(recipe.id).isEqualTo(1L)
        assertThat(recipe.name).isEqualTo("Traditional spare ribs baked")
    }

    @Test
    fun `레시피의 재료 목록을 불러온다`() = runTest {
        val viewModel = loadedViewModel(recipeId = 1L)

        assertThat(viewModel.success().details.ingredients.map { it.ingredient.name })
            .containsExactly("Pork", "Onion", "Pepper", "Tomato")
    }

    @Test
    fun `레시피의 조리 순서를 불러온다`() = runTest {
        val viewModel = loadedViewModel(recipeId = 1L)

        val procedures = viewModel.success().details.procedures
        assertThat(procedures.map { it.step }).containsExactly(1, 2, 3, 4)
        assertThat(procedures.all { it.recipeId == 1L }).isTrue()
    }

    @Test
    fun `없는 recipeId면 Error 상태가 된다`() = runTest {
        val viewModel = loadedViewModel(recipeId = -1L)

        assertThat(viewModel.state.value).isEqualTo(RecipeDetailState.Error(UiText.StringResource(R.string.error_not_found)))
    }

    @Test
    fun `레시피 Repository가 실패하면 Error 상태가 된다`() = runTest {
        val errorRepository = RemoteRecipeRepository(
            FakeRecipeDataSource(statusCode = StatusCode.InternalServerError),
        )
        val viewModel = loadedViewModel(recipeRepository = errorRepository)

        assertThat(viewModel.state.value).isEqualTo(RecipeDetailState.Error(UiText.StringResource(R.string.error_server)))
    }

    @Test
    fun `조리 순서 Repository가 실패하면 Error 상태가 된다`() = runTest {
        val errorRepository = RemoteProcedureRepository(
            FakeProcedureDataSource(statusCode = StatusCode.InternalServerError),
        )
        val viewModel = loadedViewModel(procedureRepository = errorRepository)

        assertThat(viewModel.state.value).isEqualTo(RecipeDetailState.Error(UiText.StringResource(R.string.error_server)))
    }

    @Test
    fun `리뷰 수는 표시용 문자열로 바꿔서 들고 있다`() = runTest {
        val viewModel = loadedViewModel(recipeId = 1L)
        val reviewCount = viewModel.success().details.recipe.reviewCount

        assertThat(viewModel.success().reviewCountText).isEqualTo(formatReviewCount(reviewCount))
    }

    @Test
    fun `처음에는 Ingredient 탭이고 탭을 누르면 바뀐다`() = runTest {
        val viewModel = loadedViewModel()
        assertThat(viewModel.success().selectedTab).isEqualTo(RecipeDetailTab.Ingredient)

        viewModel.onAction(RecipeDetailAction.OnTabSelect(RecipeDetailTab.Procedure))

        assertThat(viewModel.success().selectedTab).isEqualTo(RecipeDetailTab.Procedure)
    }

    @Test
    fun `로딩 중에는 탭을 눌러도 상태가 바뀌지 않는다`() = runTest {
        val viewModel = createViewModel()

        viewModel.onAction(RecipeDetailAction.OnTabSelect(RecipeDetailTab.Procedure))

        assertThat(viewModel.state.value).isEqualTo(RecipeDetailState.Loading)
    }

    @Test
    fun `뒤로가기를 누르면 뒤로 이동 이벤트가 온다`() = runTest {
        val viewModel = loadedViewModel()

        viewModel.events.test {
            viewModel.onAction(RecipeDetailAction.OnBackClick)

            assertThat(awaitItem()).isEqualTo(RecipeDetailEvent.NavigateBack)
        }
    }

    @Test
    fun `리뷰 수 표시 형식`() {
        assertThat(formatReviewCount(860)).isEqualTo("860")
        assertThat(formatReviewCount(1500)).isEqualTo("1.5k")
        assertThat(formatReviewCount(13000)).isEqualTo("13k")
    }
}

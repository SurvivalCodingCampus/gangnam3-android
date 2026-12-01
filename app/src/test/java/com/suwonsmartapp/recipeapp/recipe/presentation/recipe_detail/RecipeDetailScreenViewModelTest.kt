@file:Suppress("NonAsciiCharacters")

package com.suwonsmartapp.recipeapp.recipe.presentation.recipe_detail

import com.suwonsmartapp.recipeapp.core.network.StatusCode
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeIngredientDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeProcedureDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeRecipeDataSource
import com.suwonsmartapp.recipeapp.recipe.data.repositories.IngredientRepositoryImpl
import com.suwonsmartapp.recipeapp.recipe.data.repositories.ProcedureRepositoryImpl
import com.suwonsmartapp.recipeapp.recipe.data.repositories.RecipeRepositoryImpl
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.IngredientRepository
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.ProcedureRepository
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.RecipeRepository
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.GetRecipeDetailsUseCase
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.GetRecipeUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RecipeDetailScreenViewModelTest {
    private val recipeRepository = RecipeRepositoryImpl(FakeRecipeDataSource())
    private val ingredientRepository = IngredientRepositoryImpl(FakeIngredientDataSource())
    private val procedureRepository = ProcedureRepositoryImpl(FakeProcedureDataSource())

    @BeforeEach
    fun setUp() {
        // Repository의 delay(1초)를 advanceUntilIdle()로 넘기려고 StandardTestDispatcher 사용
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(
        recipeId: Long = 1L,
        recipeRepository: RecipeRepository = this.recipeRepository,
        ingredientRepository: IngredientRepository = this.ingredientRepository,
        procedureRepository: ProcedureRepository = this.procedureRepository,
    ) = RecipeDetailScreenViewModel(
        recipeId = recipeId,
        getRecipeDetailsUseCase = GetRecipeDetailsUseCase(
            getRecipeUseCase = GetRecipeUseCase(recipeRepository),
            ingredientRepository = ingredientRepository,
            procedureRepository = procedureRepository,
        ),
    )

    // ViewModel을 만들고 로딩이 끝날 때까지 시간을 넘김
    private fun TestScope.loadedViewModel(
        recipeId: Long = 1L,
        recipeRepository: RecipeRepository = this@RecipeDetailScreenViewModelTest.recipeRepository,
        ingredientRepository: IngredientRepository = this@RecipeDetailScreenViewModelTest.ingredientRepository,
        procedureRepository: ProcedureRepository = this@RecipeDetailScreenViewModelTest.procedureRepository,
    ): RecipeDetailScreenViewModel {
        val viewModel = createViewModel(recipeId, recipeRepository, ingredientRepository, procedureRepository)
        advanceUntilIdle()
        return viewModel
    }

    private fun RecipeDetailScreenViewModel.success() =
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
        assertThat(procedures).allMatch { it.recipeId == 1L }
    }

    @Test
    fun `없는 recipeId면 Error 상태가 된다`() = runTest {
        val viewModel = loadedViewModel(recipeId = -1L)

        assertThat(viewModel.state.value).isEqualTo(RecipeDetailState.Error("널 데이터 에러"))
    }

    @Test
    fun `레시피 Repository가 실패하면 Error 상태가 된다`() = runTest {
        val errorRepository = RecipeRepositoryImpl(
            FakeRecipeDataSource(statusCode = StatusCode.InternalServerError),
        )
        val viewModel = loadedViewModel(recipeRepository = errorRepository)

        assertThat(viewModel.state.value).isEqualTo(RecipeDetailState.Error("서버 문제"))
    }

    @Test
    fun `재료 Repository가 실패하면 Error 상태가 된다`() = runTest {
        val errorRepository = IngredientRepositoryImpl(
            FakeIngredientDataSource(statusCode = StatusCode.InternalServerError),
        )
        val viewModel = loadedViewModel(ingredientRepository = errorRepository)

        assertThat(viewModel.state.value).isEqualTo(RecipeDetailState.Error("서버 문제"))
    }

    @Test
    fun `조리 순서 Repository가 실패하면 Error 상태가 된다`() = runTest {
        val errorRepository = ProcedureRepositoryImpl(
            FakeProcedureDataSource(statusCode = StatusCode.InternalServerError),
        )
        val viewModel = loadedViewModel(procedureRepository = errorRepository)

        assertThat(viewModel.state.value).isEqualTo(RecipeDetailState.Error("서버 문제"))
    }
}

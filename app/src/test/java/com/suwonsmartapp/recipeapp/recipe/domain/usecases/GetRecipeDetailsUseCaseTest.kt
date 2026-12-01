@file:Suppress("NonAsciiCharacters")

package com.suwonsmartapp.recipeapp.recipe.domain.usecases

import com.suwonsmartapp.recipeapp.core.network.NetworkError
import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.core.network.StatusCode
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeIngredientDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeProcedureDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeRecipeDataSource
import com.suwonsmartapp.recipeapp.recipe.data.repositories.IngredientRepositoryImpl
import com.suwonsmartapp.recipeapp.recipe.data.repositories.ProcedureRepositoryImpl
import com.suwonsmartapp.recipeapp.recipe.data.repositories.RecipeRepositoryImpl
import kotlinx.coroutines.test.runTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class GetRecipeDetailsUseCaseTest {
    private fun createUseCase(
        recipeStatus: StatusCode = StatusCode.Ok,
        ingredientDataSource: FakeIngredientDataSource = FakeIngredientDataSource(),
        procedureStatus: StatusCode = StatusCode.Ok,
    ) = GetRecipeDetailsUseCase(
        getRecipeUseCase = GetRecipeUseCase(
            RecipeRepositoryImpl(FakeRecipeDataSource(statusCode = recipeStatus)),
        ),
        ingredientRepository = IngredientRepositoryImpl(ingredientDataSource),
        procedureRepository = ProcedureRepositoryImpl(FakeProcedureDataSource(statusCode = procedureStatus)),
    )

    @Test
    fun `레시피, 재료, 조리 순서를 합쳐서 돌려준다`() = runTest {
        val details = (createUseCase()(1L) as Result.Success).value

        assertThat(details.recipe.id).isEqualTo(1L)
        assertThat(details.ingredients.map { it.ingredient.name })
            .containsExactly("Pork", "Onion", "Pepper", "Tomato")
        assertThat(details.procedures.map { it.step }).containsExactly(1, 2, 3, 4)
        assertThat(details.procedures).allMatch { it.recipeId == 1L }
    }

    @Test
    fun `재료 이름과 이미지는 재료 원본 기준으로 덮어쓴다`() = runTest {
        val ingredientDataSource = FakeIngredientDataSource(
            ingredientsJson = """{ "ingredients": [ { "id": 3, "name": "Pork belly", "image": "new.jpg" } ] }""",
        )

        val details = (createUseCase(ingredientDataSource = ingredientDataSource)(1L) as Result.Success).value

        val pork = details.ingredients.first { it.ingredient.id == 3L }
        assertThat(pork.ingredient.name).isEqualTo("Pork belly")
        assertThat(pork.ingredient.image).isEqualTo("new.jpg")
        assertThat(pork.amount).isEqualTo(500)
        // 원본에 없는 재료는 그대로
        assertThat(details.ingredients.first { it.ingredient.id == 9L }.ingredient.name).isEqualTo("Onion")
    }

    @Test
    fun `조리 순서가 없는 레시피는 빈 목록을 돌려준다`() = runTest {
        val details = (createUseCase()(4L) as Result.Success).value

        assertThat(details.procedures).isEmpty()
    }

    @Test
    fun `없는 레시피 id면 NULL_DATA_ERR를 돌려준다`() = runTest {
        assertThat(createUseCase()(-1L)).isEqualTo(Result.Error(NetworkError.NULL_DATA_ERR))
    }

    @Test
    fun `레시피 조회가 실패하면 에러를 돌려준다`() = runTest {
        val useCase = createUseCase(recipeStatus = StatusCode.InternalServerError)

        assertThat(useCase(1L)).isEqualTo(Result.Error(NetworkError.SERVER_ERR))
    }

    @Test
    fun `재료 조회가 실패하면 에러를 돌려준다`() = runTest {
        val useCase = createUseCase(
            ingredientDataSource = FakeIngredientDataSource(statusCode = StatusCode.InternalServerError),
        )

        assertThat(useCase(1L)).isEqualTo(Result.Error(NetworkError.SERVER_ERR))
    }

    @Test
    fun `조리 순서 조회가 실패하면 에러를 돌려준다`() = runTest {
        val useCase = createUseCase(procedureStatus = StatusCode.InternalServerError)

        assertThat(useCase(1L)).isEqualTo(Result.Error(NetworkError.SERVER_ERR))
    }
}

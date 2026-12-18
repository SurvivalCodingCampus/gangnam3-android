package com.suwonsmartapp.recipeapp.domain.use_case

import com.suwonsmartapp.recipeapp.core.Result
import com.suwonsmartapp.recipeapp.data.repository.FakeRecipeRepository
import com.suwonsmartapp.recipeapp.domain.model.Recipe
import com.suwonsmartapp.recipeapp.domain.repository.RecipeRepository
import kotlinx.coroutines.test.runTest
import org.junit.Test

import org.junit.Assert.*

class GetSavedRecipesUseCaseTest {

    @Test
    fun getSavedRecipesUseCaseTest() = runTest {
        val useCase = GetSavedRecipesUseCase(
            repository = FakeRecipeRepository()
        )

        when (val result = useCase.execute()) {
            is Result.Error<String> -> {
                assertEquals("레시피 가져오기 에러", result.error)
            }

            is Result.Success<List<Recipe>> -> {
                assertEquals(10, result.value.size)
            }
        }
    }

    @Test
    fun getSavedRecipesUseCaseErrorTest() = runTest {
        val useCase = GetSavedRecipesUseCase(
            repository = object : RecipeRepository {
                override suspend fun getRecipes(): List<Recipe> {
                    throw Exception()
                }

                override suspend fun getRecipe(id: String): Recipe? = null
            }
        )

        when (val result = useCase.execute()) {
            is Result.Error<String> -> {
                assertEquals("레시피 가져오기 에러", result.error)
            }

            is Result.Success<List<Recipe>> -> {
                assertEquals(10, result.value.size)
            }
        }
    }
}
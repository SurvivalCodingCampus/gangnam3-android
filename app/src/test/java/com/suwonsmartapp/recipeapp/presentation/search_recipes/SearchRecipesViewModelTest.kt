package com.suwonsmartapp.recipeapp.presentation.search_recipes

import com.suwonsmartapp.recipeapp.data.repository.BookmarkRepositoryImpl
import com.suwonsmartapp.recipeapp.domain.model.Recipe
import com.suwonsmartapp.recipeapp.domain.repository.RecipeRepository
import com.suwonsmartapp.recipeapp.utils.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class SearchRecipesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val emptyRepository = object : RecipeRepository {
        override suspend fun getRecipes(): List<Recipe> = emptyList()
    }

    private val failingRepository = object : RecipeRepository {
        override suspend fun getRecipes(): List<Recipe> = throw IOException("network")
    }

    @Test
    fun `레시피 로드에 실패하면 네트워크 오류 토스트 이벤트를 보낸다`() = runTest {
        val viewModel = SearchRecipesViewModel(failingRepository, BookmarkRepositoryImpl())

        assertEquals(SearchSideEffect.ShowNetworkErrorToast, viewModel.sideEffect.first())
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `필터를 적용하면 바텀시트 닫기 이벤트를 보낸다`() = runTest {
        val viewModel = SearchRecipesViewModel(emptyRepository, BookmarkRepositoryImpl())

        viewModel.onAction(
            SearchRecipesAction.FilterApplied(time = "NEWEST", minRate = 4, category = "ALL"),
        )

        assertEquals(SearchSideEffect.CloseBottomSheet, viewModel.sideEffect.first())
        assertEquals(4, viewModel.state.value.filterSearchState.rate)
        assertEquals(FilterTime.NEWEST, viewModel.state.value.filterSearchState.time)
    }
}

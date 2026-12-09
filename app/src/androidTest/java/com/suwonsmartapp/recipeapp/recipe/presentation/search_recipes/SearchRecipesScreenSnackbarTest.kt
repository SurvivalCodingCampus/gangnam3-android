package com.suwonsmartapp.recipeapp.recipe.presentation.search_recipes

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SearchRecipesScreenSnackbarTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun 스낵바_상태로_메시지를_띄우면_스낵바가_표시된다() {
        composeTestRule.setContent {
            // ViewModel 없이 SnackbarHostState로 직접 스낵바를 띄움
            val snackbarHostState = remember { SnackbarHostState() }
            LaunchedEffect(Unit) {
                snackbarHostState.showSnackbar("필터가 적용되었습니다")
            }

            SearchRecipesScreen(
                state = SearchUiState(result = SearchResult.Success(emptyList())),
                onAction = {},
                isSearching = false,
                snackbarHostState = snackbarHostState,
            )
        }

        composeTestRule.onNodeWithText("필터가 적용되었습니다").assertIsDisplayed()
    }
}

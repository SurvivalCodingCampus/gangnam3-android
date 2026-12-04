package com.suwonsmartapp.recipeapp.recipe.presentation.search_recipes

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SearchRecipesScreenSnackbarTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun 스낵바_메시지를_보내면_화면에_표시된다() {
        val snackbarHostState = SnackbarHostState()

        composeTestRule.setContent {
            SearchRecipesScreen(
                state = SearchUiState(result = SearchResult.Success(emptyList())),
                onAction = {},
                snackbarHostState = snackbarHostState,
            )
        }

        // ViewModel 없이 hostState로 직접 스낵바를 띄움
        CoroutineScope(Dispatchers.Main).launch {
            snackbarHostState.showSnackbar("필터가 적용되었습니다")
        }

        composeTestRule.onNodeWithText("필터가 적용되었습니다").assertIsDisplayed()
    }
}

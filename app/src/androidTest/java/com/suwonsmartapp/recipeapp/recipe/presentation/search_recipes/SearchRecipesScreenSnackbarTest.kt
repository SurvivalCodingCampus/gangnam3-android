package com.suwonsmartapp.recipeapp.recipe.presentation.search_recipes

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SearchRecipesScreenSnackbarTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun 필터_적용_이벤트를_보내면_스낵바가_표시된다() {
        composeTestRule.setContent {
            SearchRecipesScreen(
                state = SearchUiState(result = SearchResult.Success(emptyList())),
                onAction = {},
                // ViewModel 없이 이벤트 Flow로 직접 스낵바를 띄움
                event = flowOf(SearchRecipesEvent.ShowFilterAppliedMessage),
            )
        }

        composeTestRule.onNodeWithText("필터가 적용되었습니다").assertIsDisplayed()
    }
}

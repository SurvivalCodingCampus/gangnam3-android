package com.example.gangnam3.presentation

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.gangnam3.data.model.Recipe
import com.example.gangnam3.presentation.home.HomeDishCard
import com.example.gangnam3.presentation.home.HomeRoot
import com.example.gangnam3.presentation.home.HomeScreen
import com.example.gangnam3.presentation.home.HomeState
import com.example.gangnam3.presentation.search_recipes.SearchRecipesRoot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Root가 Factory로 ViewModel을 만들고 상태와 이벤트를 화면에 연결하는지 검증한다. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w375dp-h812dp-mdpi")
class RootScreensTest {
    // viewModel()에는 ViewModel을 보관할 액티비티가 필요하다.
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `홈에서 카테고리를 누르면 해당 레시피만 보인다`() {
        compose.setContent { HomeRoot(onSearchClick = {}) }
        compose.onNodeWithText("Traditional spare ribs baked").assertIsDisplayed()

        compose.onNodeWithText("Indian").performClick()

        compose.onNodeWithText("Spicy Chicken Tikka").assertIsDisplayed()
        compose.onNodeWithText("Traditional spare ribs baked").assertDoesNotExist()
    }

    @Test
    fun `홈의 검색 영역과 필터 버튼은 검색 이동을 요청한다`() {
        var clicks = 0
        compose.setContent { HomeRoot(onSearchClick = { clicks++ }) }

        compose.onNodeWithText("Search recipe").performClick()
        compose.onNodeWithContentDescription("Filter").performClick()

        compose.runOnIdle { assertEquals(2, clicks) }
    }

    @Test
    fun `홈은 빈 결과를 안내한다`() {
        compose.setContent { HomeScreen(HomeState(), {}, {}, {}) }

        compose.onNodeWithText("해당 카테고리의 레시피가 없습니다.").assertIsDisplayed()
    }

    @Test
    fun `홈은 오류 문구를 우선 표시한다`() {
        compose.setContent { HomeScreen(HomeState(errorMessage = "네트워크 오류"), {}, {}, {}) }

        compose.onNodeWithText("네트워크 오류").assertIsDisplayed()
        compose.onNodeWithText("해당 카테고리의 레시피가 없습니다.").assertDoesNotExist()
    }

    @Test
    fun `선택한 카테고리 칩만 선택 상태로 읽힌다`() {
        compose.setContent { HomeRoot(onSearchClick = {}) }

        compose.onNodeWithText("Indian").assertIsNotSelected().performClick().assertIsSelected()
        compose.onNodeWithText("All").assertIsNotSelected()
    }

    @Test
    fun `오류가 나도 목록을 유지하고 다시 시도를 누를 수 있다`() {
        var retried = false
        val recipe = Recipe(1, "Lamb", "A", "20 min", 4.0, "")
        compose.setContent {
            HomeScreen(
                HomeState(allRecipes = listOf(recipe), filteredRecipes = listOf(recipe), errorMessage = "오류"),
                {}, {}, {}, onRetry = { retried = true }
            )
        }

        compose.onNodeWithText("Lamb").assertIsDisplayed()
        compose.onNodeWithText("다시 시도").performClick()

        compose.runOnIdle { assertEquals(true, retried) }
    }

    @Test
    fun `글꼴이 두 배여도 카드의 조리 시간이 잘리지 않는다`() {
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f, fontScale = 2f)) {
                HomeDishCard(
                    Recipe(1, "Classic Spaghetti Carbonara", "A", "20 min", 4.0, ""),
                    onBookmarkClick = {},
                    modifier = Modifier.testTag("card")
                )
            }
        }

        val card = compose.onNodeWithTag("card").getUnclippedBoundsInRoot()
        val time = compose.onNodeWithText("20 min", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue(time.bottom <= card.bottom)
        assertTrue(time.bottom - time.top >= 32.dp) // 16sp 줄 높이의 두 배가 확보되어야 한다
    }

    @Test
    @Config(qualifiers = "w812dp-h375dp-land-mdpi")
    fun `가로 화면에서도 필터를 적용할 수 있다`() {
        compose.setContent { SearchRecipesRoot(onBackClick = {}) }
        compose.onNodeWithContentDescription("Filter").performClick()

        compose.onNodeWithText("Chinese").performScrollTo().performClick()
        compose.onNodeWithText("Filter").performScrollTo().assertIsDisplayed().assertHeightIsAtLeast(37.dp).performClick()

        compose.onNodeWithText("Filter Search").assertDoesNotExist()
        compose.onNodeWithText("1 results").assertIsDisplayed()
    }

    @Test
    fun `필터 시트의 선택은 회전해도 유지된다`() {
        val tester = StateRestorationTester(compose)
        tester.setContent { SearchRecipesRoot(onBackClick = {}) }
        compose.onNodeWithContentDescription("Filter").performClick()
        compose.onNodeWithContentDescription("별점 4점 이상").performClick()

        tester.emulateSavedInstanceStateRestore()

        compose.onNodeWithContentDescription("별점 4점 이상").assertIsSelected()
    }

    @Test
    fun `검색에서 필터를 적용하면 시트가 닫히고 결과가 바뀐다`() {
        compose.setContent { SearchRecipesRoot(onBackClick = {}) }
        compose.onNodeWithText("Traditional spare ribs baked").assertIsDisplayed()

        compose.onNodeWithContentDescription("Filter").performClick()
        compose.onNodeWithText("Chinese").performClick()
        compose.onNodeWithText("Filter").performClick()

        compose.onNodeWithText("Filter Search").assertDoesNotExist()
        compose.onNodeWithText("Sweet & Sour Pork").assertIsDisplayed()
        compose.onNodeWithText("Search Result").assertIsDisplayed()
        compose.onNodeWithText("Traditional spare ribs baked").assertDoesNotExist()
    }
}

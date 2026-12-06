package com.suwonsmartapp.recipeapp.auth.presentation.splash

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SplashScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun 비활성화되면_Start_Cooking을_눌러도_반응이_없다() {
        var clickCount = 0
        composeTestRule.setContent {
            SplashScreen(state = SplashState(isNetworkConnected = false), onAction = { clickCount++ })
        }

        composeTestRule.onNodeWithText("Start Cooking", useUnmergedTree = true).performClick()

        assertEquals(0, clickCount)
    }

    @Test
    fun 활성화되면_Start_Cooking을_누를_수_있다() {
        var clickCount = 0
        composeTestRule.setContent {
            SplashScreen(state = SplashState(isNetworkConnected = true), onAction = { clickCount++ })
        }

        composeTestRule.onNodeWithText("Start Cooking", useUnmergedTree = true).performClick()

        assertEquals(1, clickCount)
    }

    @Test
    fun 스낵바_메시지를_보내면_화면에_표시된다() {
        val snackbarHostState = SnackbarHostState()
        composeTestRule.setContent {
            SplashScreen(state = SplashState(isNetworkConnected = false), onAction = {}, snackbarHostState = snackbarHostState)
        }

        CoroutineScope(Dispatchers.Main).launch {
            snackbarHostState.showSnackbar("네트워크에 연결되어 있지 않습니다")
        }

        composeTestRule.onNodeWithText("네트워크에 연결되어 있지 않습니다").assertIsDisplayed()
    }
}

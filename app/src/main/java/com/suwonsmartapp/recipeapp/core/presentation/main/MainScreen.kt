package com.suwonsmartapp.recipeapp.core.presentation.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.suwonsmartapp.recipeapp.core.extension.replace
import com.suwonsmartapp.recipeapp.core.presentation.component.navigation.BottomNavBar
import com.suwonsmartapp.recipeapp.core.presentation.component.navigation.NavTab
import com.suwonsmartapp.recipeapp.core.presentation.theme.AppColors
import com.suwonsmartapp.recipeapp.core.presentation.theme.AppTextStyles
import com.suwonsmartapp.recipeapp.core.routing.NotificationsKey
import com.suwonsmartapp.recipeapp.core.routing.ProfileKey
import com.suwonsmartapp.recipeapp.recipe.presentation.navigation.HomeKey
import com.suwonsmartapp.recipeapp.recipe.presentation.navigation.SavedRecipesKey

// 하단 네비바를 가진 메인 화면
// body에 내부 백스택(탭 화면)을 그리는 NavDisplay가 들어옴
@Composable
fun MainScreen(
    backStack: NavBackStack<NavKey>,
    body: @Composable () -> Unit,
    onAddClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppColors.white),
    ) {
        // 탭 화면 (시스템 하단바 여백은 네비바가 챙기므로 여기선 빼줌)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .consumeWindowInsets(WindowInsets.navigationBars),
        ) {
            body()
        }

        BottomNavBar(
            selectedTab = backStack.lastOrNull().toNavTab(),
            // 탭 이동은 스택에 쌓지 않고 교체
            onTabClick = { tab -> backStack.replace(tab.toNavKey()) },
            onAddClick = onAddClick,
        )
    }
}

private fun NavTab.toNavKey(): NavKey = when (this) {
    NavTab.HOME -> HomeKey
    NavTab.SAVED -> SavedRecipesKey
    NavTab.NOTIFICATION -> NotificationsKey
    NavTab.PROFILE -> ProfileKey
}

private fun NavKey?.toNavTab(): NavTab = when (this) {
    SavedRecipesKey -> NavTab.SAVED
    NotificationsKey -> NavTab.NOTIFICATION
    ProfileKey -> NavTab.PROFILE
    else -> NavTab.HOME
}

// 인터랙티브 모드에서 탭을 누르면 선택 아이콘과 body 글자가 같이 바뀜
@Preview(showBackground = true)
@Composable
private fun MainScreenPreview() {
    val backStack = remember { NavBackStack<NavKey>(HomeKey) }

    MainScreen(
        backStack = backStack,
        body = {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = backStack.lastOrNull().toNavTab().label,
                    color = AppColors.black1,
                    style = AppTextStyles.mediumTextBold,
                )
            }
        },
    )
}

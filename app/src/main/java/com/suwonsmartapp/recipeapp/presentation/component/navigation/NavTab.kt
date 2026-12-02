package com.suwonsmartapp.recipeapp.presentation.component.navigation

import com.suwonsmartapp.recipeapp.core.routing.Route

// 하단 네비바 탭 (가운데 + 버튼은 탭이 아님)
sealed class NavTab(
    val route: Route,
    val label: String,
) {
    data object Home : NavTab(Route.Home, "Home")
    data object Saved : NavTab(Route.SavedRecipes, "Saved")
    data object Notification : NavTab(Route.Notification, "Notification")
    data object Profile : NavTab(Route.Profile, "Profile")

    companion object {
        // enum과 달리 entries가 자동 생성되지 않아서 직접 만든다
        val entries: List<NavTab> by lazy { listOf(Home, Saved, Notification, Profile) }
    }
}
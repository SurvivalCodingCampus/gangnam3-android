package com.suwonsmartapp.recipeapp.presentation.component.navigation

import androidx.annotation.DrawableRes
import com.suwonsmartapp.recipeapp.R
import com.suwonsmartapp.recipeapp.core.routing.Route

// 하단 네비바 탭 (가운데 + 버튼은 탭이 아님)
enum class NavTab(
    val route: Route,
    val label: String,
    @param:DrawableRes val iconRes: Int,
) {
    HOME(Route.Home, "Home", R.drawable.ic_nav_home),
    SAVED(Route.SavedRecipes, "Saved", R.drawable.ic_nav_bookmark),
    NOTIFICATION(Route.Notification, "Notification", R.drawable.ic_nav_notification),
    PROFILE(Route.Profile, "Profile", R.drawable.ic_nav_profile),
}

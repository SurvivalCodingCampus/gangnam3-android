package com.suwonsmartapp.recipeapp.presentation.component.navigation

import com.suwonsmartapp.recipeapp.core.routing.Route

// 하단 네비바 탭 (가운데 + 버튼은 탭이 아님)
// interface는 생성자가 없어서 값을 각 object에서 override 한다
sealed interface NavTab {
    val route: Route
    val label: String

    data object Home : NavTab {
        override val route: Route = Route.Home
        override val label: String = "Home"
    }

    data object Saved : NavTab {
        override val route: Route = Route.SavedRecipes
        override val label: String = "Saved"
    }

    data object Notification : NavTab {
        override val route: Route = Route.Notification
        override val label: String = "Notification"
    }

    data object Profile : NavTab {
        override val route: Route = Route.Profile
        override val label: String = "Profile"
    }

    companion object {
        // enum과 달리 entries가 자동 생성되지 않아서 직접 만든다
        val entries: List<NavTab> by lazy { listOf(Home, Saved, Notification, Profile) }
    }
}

package com.example.gangnam3.presentation.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.gangnam3.core.routing.Route
import com.example.gangnam3.presentation.home.HomeScreen

private val PrimaryGreen = Color(0xFF129575)
private val UnselectedGray = Color(0xFFD9D9D9)

private enum class MainTab(
    val route: Route,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME(Route.Home, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    SAVED(Route.SavedRecipes, "Saved", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder),
    NOTIFICATIONS(Route.Notifications, "Notifications", Icons.Filled.Notifications, Icons.Outlined.Notifications),
    PROFILE(Route.Profile, "Profile", Icons.Filled.Person, Icons.Outlined.Person)
}

@Composable
fun MainScreen(
    modifier: Modifier = Modifier
) {
    val tabBackStack = rememberNavBackStack(Route.Home)
    val currentTabRoute = tabBackStack.lastOrNull() ?: Route.Home

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.White,
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                MainTab.entries.forEach { tab ->
                    val isSelected = currentTabRoute == tab.route
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            if (!isSelected) {
                                // 탭 스택을 누적하지 않고 교체 → 뒤로 가기 시 앱 종료
                                tabBackStack.clear()
                                tabBackStack.add(tab.route)
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryGreen,
                            unselectedIconColor = UnselectedGray,
                            indicatorColor = Color(0xFFE8F5F1)
                        ),
                        alwaysShowLabel = false
                    )
                }
            }
        }
    ) { innerPadding ->
        NavDisplay(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            backStack = tabBackStack,
            entryProvider = entryProvider {
                entry<Route.Home> {
                    HomeScreen()
                }
                entry<Route.SavedRecipes> {
                    TabPlaceholderScreen(title = "Saved Recipes")
                }
                entry<Route.Notifications> {
                    TabPlaceholderScreen(title = "Notifications")
                }
                entry<Route.Profile> {
                    TabPlaceholderScreen(title = "Profile")
                }
            }
        )
    }
}

@Composable
private fun TabPlaceholderScreen(title: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = title)
    }
}
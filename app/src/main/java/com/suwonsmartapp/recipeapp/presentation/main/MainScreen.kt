package com.suwonsmartapp.recipeapp.presentation.main

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import com.suwonsmartapp.recipeapp.core.routing.Route
import com.suwonsmartapp.recipeapp.presentation.component.navigation.BottomNavBar
import com.suwonsmartapp.recipeapp.presentation.component.navigation.NavTab
import com.suwonsmartapp.recipeapp.ui.AppColors

@Composable
fun MainScreen(
    currentRoute: NavKey,
    onTabClick: (Route) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (Modifier) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        containerColor = AppColors.white,
        bottomBar = {
            BottomNavBar(
                selectedTab = NavTab.entries.first { it.route == currentRoute },
                onTabClick = { tab ->
                    if (tab.route != currentRoute) onTabClick(tab.route)
                },
                onAddClick = {},
            )
        },
    ) { innerPadding ->
        content(
            Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
        )
    }
}

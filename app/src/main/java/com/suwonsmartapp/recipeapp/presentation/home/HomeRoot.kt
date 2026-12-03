package com.suwonsmartapp.recipeapp.presentation.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun HomeRoot(
    onRecipeClick: (String) -> Unit = {},
    onSearchClick: () -> Unit = {},
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory),
) {
    val state by viewModel.state.collectAsState()
    HomeScreen(
        state = state,
        onRecipeClick = onRecipeClick,
        onSearchClick = onSearchClick,
        onSelectCategory = { category -> viewModel.onSelectCategory(category) },
        onBookmarkClick = { recipeId -> viewModel.onBookmarkClick(recipeId) },
    )
}
package com.suwonsmartapp.recipeapp.recipe.presentation.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeRoot(
    onNavigateToSearch: () -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel.events) {
        viewModel.events.collect { event ->
            when (event) {
                HomeEvent.NavigateToSearch -> onNavigateToSearch()
            }
        }
    }

    HomeScreen(
        state = state,
        onAction = viewModel::onAction,
    )
}

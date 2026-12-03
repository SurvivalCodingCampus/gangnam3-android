package com.suwonsmartapp.recipeapp.presentation.saved_recipes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SavedRecipesRoot(
    viewModel: SavedRecipesViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    SavedRecipesScreen(
        state = state,
        onRecipeClick = {
            viewModel.onRecipeClick(it)
        },
        toggleBookmark = {
            viewModel.toggleBookmark(it)
        }
    )
}

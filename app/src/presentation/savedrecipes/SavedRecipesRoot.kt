package com.example.gangnam3.presentation.savedrecipes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel

@Composable
fun SavedRecipesRoot(
    onRecipeClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SavedRecipesViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    SavedRecipesScreen(
        state = state,
        onRecipeClick = onRecipeClick,
        onBookmarkClick = viewModel::onBookmarkClick,
        modifier = modifier
    )
}
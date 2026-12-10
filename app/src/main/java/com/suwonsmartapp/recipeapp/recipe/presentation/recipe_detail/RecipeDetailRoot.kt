package com.suwonsmartapp.recipeapp.recipe.presentation.recipe_detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun RecipeDetailRoot(
    recipeId: Long,
    onNavigateBack: () -> Unit,
    // recipeId는 생성자 파라미터로 넘김 (Koin parametersOf)
    viewModel: RecipeDetailViewModel = koinViewModel { parametersOf(recipeId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel.events) {
        viewModel.events.collect { event ->
            when (event) {
                RecipeDetailEvent.NavigateBack -> onNavigateBack()
            }
        }
    }

    RecipeDetailScreen(
        state = state,
        onAction = viewModel::onAction,
    )
}

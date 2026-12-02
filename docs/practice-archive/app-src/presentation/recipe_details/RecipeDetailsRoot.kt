package com.example.gangnam3.presentation.recipe_details

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.gangnam3.domain.use_case.GetRecipeDetailsUseCase

@Composable
fun RecipeDetailsRoot(
    recipeId: Int,
    getRecipeDetailsUseCase: GetRecipeDetailsUseCase,
    onBackClick: () -> Unit,
    onPlayVideoClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: RecipeDetailsViewModel = viewModel(
        key = "recipe_details_$recipeId",
        factory = viewModelFactory {
            initializer {
                RecipeDetailsViewModel(
                    recipeId = recipeId,
                    getRecipeDetailsUseCase = getRecipeDetailsUseCase
                )
            }
        }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    RecipeDetailsScreen(
        state = state,
        onBackClick = onBackClick,
        onTabSelect = viewModel::onTabSelect,
        onFollowClick = viewModel::onFollowClick,
        onPlayVideoClick = onPlayVideoClick,
        modifier = modifier
    )
}
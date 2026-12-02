package com.example.gangnam3.presentation.ingredient

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.gangnam3.domain.use_case.GetRecipeWithIngredientsUseCase

@Composable
fun IngredientRoot(
    recipeId: Int,
    getRecipeWithIngredientsUseCase: GetRecipeWithIngredientsUseCase,
    onBackClick: () -> Unit,
    onProcedureTabClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: IngredientViewModel = viewModel(
        key = "ingredient_$recipeId",
        factory = viewModelFactory {
            initializer {
                IngredientViewModel(
                    recipeId = recipeId,
                    getRecipeWithIngredientsUseCase = getRecipeWithIngredientsUseCase
                )
            }
        }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    IngredientScreen(
        state = state,
        onBackClick = onBackClick,
        onFollowClick = viewModel::onFollowClick,
        onProcedureTabClick = { onProcedureTabClick(recipeId) },
        modifier = modifier
    )
}
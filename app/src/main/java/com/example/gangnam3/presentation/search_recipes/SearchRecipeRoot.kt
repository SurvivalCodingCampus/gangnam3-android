package com.example.gangnam3.presentation.search_recipes

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun SearchRecipeRoot(
    viewModel: SearchRecipeViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToRecipeDetail: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(viewModel.sideEffect) {
        viewModel.sideEffect.collect { effect ->
            when (effect) {
                is SearchRecipeSideEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
                is SearchRecipeSideEffect.DismissFilterBottomSheet -> {
                    // ModalBottomSheet state를 사용하는 경우 sheetState.hide() 처리
                }
                is SearchRecipeSideEffect.NavigateToRecipeDetail -> {
                    onNavigateToRecipeDetail(effect.recipeId)
                }
                is SearchRecipeSideEffect.NavigateBack -> {
                    onNavigateBack()
                }
            }
        }
    }

    SearchRecipeScreen(
        state = state,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}
package com.suwonsmartapp.recipeapp.recipe.presentation.search_recipes

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.suwonsmartapp.recipeapp.R
import org.koin.androidx.compose.koinViewModel

@Composable
fun SearchRecipesRoot(
    onNavigateBack: () -> Unit,
    viewModel: SearchRecipesViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val filterAppliedMessage = stringResource(R.string.search_filter_applied)
    val filterCanceledMessage = stringResource(R.string.search_filter_canceled)

    LaunchedEffect(viewModel.events) {
        viewModel.events.collect { event ->
            when (event) {
                SearchRecipesEvent.ShowFilterAppliedMessage -> snackbarHostState.showSnackbar(filterAppliedMessage)
                SearchRecipesEvent.ShowFilterCanceledMessage -> snackbarHostState.showSnackbar(filterCanceledMessage)
                SearchRecipesEvent.NavigateBack -> onNavigateBack()
            }
        }
    }

    SearchRecipesScreen(
        state = state,
        onAction = viewModel::onAction,
        snackbarHostState = snackbarHostState,
    )

    // 필터 하단 시트는 Screen 밖(Root)에 둠 -> Screen은 화면만 그려서 테스트/프리뷰가 쉬움
    // 표시 여부는 여전히 state가 결정
    if (state.isFilterSheetVisible) {
        FilterSearchBottomSheet(
            initialState = state.filter,
            onFilterClick = { filter ->
                viewModel.onAction(
                    SearchRecipesAction.OnFilterApply(
                        time = filter.time,
                        minRate = filter.rate,
                        category = filter.category,
                    ),
                )
            },
            onDismissRequest = { viewModel.onAction(SearchRecipesAction.OnFilterDismiss) },
        )
    }
}

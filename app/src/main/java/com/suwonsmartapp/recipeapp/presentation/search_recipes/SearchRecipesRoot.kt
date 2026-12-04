package com.suwonsmartapp.recipeapp.presentation.search_recipes

import android.widget.Toast
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.suwonsmartapp.recipeapp.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchRecipesRoot(
    onBackClick: () -> Unit = {},
    viewModel: SearchRecipesViewModel = viewModel(factory = SearchRecipesViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    var isFilterSheetVisible by rememberSaveable { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current

    // 1회성 이벤트 (SideEffect) 를 받아서 처리한다
    LaunchedEffect(viewModel) {
        viewModel.sideEffect.collect { sideEffect ->
            when (sideEffect) {
                SearchSideEffect.ShowNetworkErrorToast -> {
                    Toast.makeText(
                        context,
                        R.string.search_recipes_network_error,
                        Toast.LENGTH_SHORT,
                    ).show()
                }

                SearchSideEffect.CloseBottomSheet -> {
                    // 내려가는 애니메이션이 끝난 뒤에 화면에서 뺀다
                    sheetState.hide()
                    isFilterSheetVisible = false
                }
            }
        }
    }

    SearchRecipesScreen(
        state = state,
        onAction = viewModel::onAction,
        onBackClick = onBackClick,
        onFilterClick = {
            isFilterSheetVisible = true
        },
    )

    if (isFilterSheetVisible) {
        FilterSearchBottomSheet(
            onFilterClick = { filter ->
                viewModel.onAction(
                    SearchRecipesAction.FilterApplied(
                        time = filter.time.name,
                        minRate = filter.rate ?: 0,
                        category = filter.category.name,
                    ),
                )
            },
            onDismissRequest = { isFilterSheetVisible = false },
            initialState = state.filterSearchState,
            sheetState = sheetState,
        )
    }
}

package com.suwonsmartapp.recipeapp.recipe.presentation.saved_recipes

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.suwonsmartapp.recipeapp.R
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import org.koin.androidx.compose.koinViewModel

@Composable
fun SavedRecipesRoot(
    onNavigateToRecipeDetail: (Long) -> Unit,
    viewModel: SavedRecipesViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    // 스크롤 위치는 UI 요소 상태 -> ViewModel로 보내지 않고 Root에서 만들어 Screen에 넘김
    val listState = rememberLazyListState()
    val lastRecipeMessage = stringResource(R.string.saved_recipes_last_recipe)

    LaunchedEffect(viewModel.events) {
        viewModel.events.collect { event ->
            when (event) {
                is SavedRecipesEvent.NavigateToRecipeDetail -> onNavigateToRecipeDetail(event.recipeId)
                SavedRecipesEvent.ShowLastRecipeMessage -> snackbarHostState.showSnackbar(lastRecipeMessage)
            }
        }
    }

    // 맨 아래 도착 여부가 false -> true로 바뀔 때만 1회 알림
    // (다시 올렸다가 내려오면 또 1회)
    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrolledToEnd() }
            .distinctUntilChanged()
            .filter { it }
            .collect { viewModel.onAction(SavedRecipesAction.OnScrolledToEnd) }
    }

    SavedRecipesScreen(
        state = state,
        onAction = viewModel::onAction,
        listState = listState,
        snackbarHostState = snackbarHostState,
    )
}

// 사용자가 실제로 스크롤해서(뒤로 갈 수 있음) 더 이상 앞으로 갈 수 없는 상태
// -> 한 화면에 다 들어오는 짧은 목록에서는 뜨지 않음
private fun LazyListState.isScrolledToEnd(): Boolean =
    canScrollBackward && !canScrollForward

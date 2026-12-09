package com.suwonsmartapp.recipeapp.recipe.presentation.saved_recipes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import org.koin.androidx.compose.koinViewModel
import com.suwonsmartapp.recipeapp.core.presentation.component.snackbar.AppSnackbarHost
import com.suwonsmartapp.recipeapp.core.presentation.theme.AppColors
import com.suwonsmartapp.recipeapp.core.presentation.theme.AppTextStyles
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Recipe
import com.suwonsmartapp.recipeapp.recipe.presentation.component.RecipeThumbnail
import com.suwonsmartapp.recipeapp.recipe.presentation.component.RecipeTimeBookmark

// ViewModel과 연결하는 Root (상태를 가진 쪽)
@Composable
fun SavedRecipesScreenRoot(
    onRecipeClick: (Long) -> Unit,
    viewModel: SavedRecipesScreenViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    // 스크롤 위치는 UI 상태 -> ViewModel로 보내지 않고 Root에서 만들어 Screen에 넘김
    val listState = rememberLazyListState()

    // 화면 이동 이벤트는 Root에서 처리
    LaunchedEffect(viewModel.event) {
        viewModel.event.collect { event ->
            when (event) {
                is SavedRecipesEvent.NavigateToRecipeDetail -> onRecipeClick(event.recipeId)
            }
        }
    }

    // 맨 아래 도착 여부가 false -> true로 바뀔 때만 1회 스낵바
    // (다시 올렸다가 내려오면 또 1회)
    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrolledToEnd() }
            .distinctUntilChanged()
            .filter { it }
            .collect { snackbarHostState.showSnackbar("마지막 레시피입니다") }
    }

    SavedRecipesScreen(
        state = state,
        onAction = viewModel::onAction,
        listState = listState,
        snackbarHostState = snackbarHostState,
    )
}

// 화면만 그리는 Screen (상태 없음)
@Composable
fun SavedRecipesScreen(
    state: SavedRecipesUiState,
    onAction: (SavedRecipesAction) -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier,
        snackbarHost = { AppSnackbarHost(hostState = snackbarHostState) },
        containerColor = AppColors.white,
        contentWindowInsets = WindowInsets.safeDrawing, // 시스템 바 영역 피하기
    ) { innerPadding ->
        SavedRecipesContent(
            modifier = Modifier.padding(innerPadding),
            state = state,
            listState = listState,
            onAction = onAction,
        )
    }
}

// 사용자가 실제로 스크롤해서(뒤로 갈 수 있음) 더 이상 앞으로 갈 수 없는 상태
// -> 한 화면에 다 들어오는 짧은 목록에서는 뜨지 않음
private fun LazyListState.isScrolledToEnd(): Boolean =
    canScrollBackward && !canScrollForward

@Composable
private fun SavedRecipesContent(
    state: SavedRecipesUiState,
    listState: LazyListState,
    onAction: (SavedRecipesAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppColors.white),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // 타이틀
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            text = "Saved recipes",
            color = AppColors.label,
            style = AppTextStyles.mediumTextBold,
            textAlign = TextAlign.Center,
        )

        when (val result = state.result) {
            SavedRecipesResult.Loading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = AppColors.primary100)
            }

            is SavedRecipesResult.Error -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = result.message,
                    color = AppColors.gray3,
                    style = AppTextStyles.normalTextRegular,
                )
            }

            is SavedRecipesResult.Success -> SavedRecipeList(
                recipes = result.recipes,
                listState = listState,
                onAction = onAction,
            )
        }
    }
}

@Composable
private fun SavedRecipeList(
    recipes: List<Recipe>,
    listState: LazyListState,
    onAction: (SavedRecipesAction) -> Unit,
) {
    // 저장된 레시피 목록
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(
            horizontal = 30.dp,
            vertical = 20.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        items(
            items = recipes,
            key = { it.id }, // 동일한 key면 skip
        ) { recipe ->
            RecipeThumbnail(
                recipe = recipe,
                modifier = Modifier
                    .width(315.dp)
                    .height(150.dp)
                    .clickable { onAction(SavedRecipesAction.RecipeClick(recipe.id)) },
            ) {
                // 우측하단: 시간, 북마크
                RecipeTimeBookmark(
                    time = recipe.time,
                    // 저장 목록에 있는 건 전부 북마크된 레시피
                    isBookmarked = true,
                    onBookmarkClick = { onAction(SavedRecipesAction.BookmarkClick(recipe.id)) },
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Loading")
@Composable
private fun SavedRecipesScreenLoadingPreview() {
    SavedRecipesScreen(
        state = SavedRecipesUiState(result = SavedRecipesResult.Loading),
        onAction = {},
    )
}

@Preview(showBackground = true, name = "Error")
@Composable
private fun SavedRecipesScreenErrorPreview() {
    SavedRecipesScreen(
        state = SavedRecipesUiState(result = SavedRecipesResult.Error("서버 문제")),
        onAction = {},
    )
}

// Interactive 모드에서 끝까지 스크롤하면 스낵바가 뜸
@Preview(showBackground = true, name = "Success")
@Composable
private fun SavedRecipesScreenSuccessPreview() {
    val recipes = List(7) { index ->
        Recipe(
            id = index.toLong() + 1,
            category = "Indian",
            name = "Traditional spare ribs baked ${index + 1}",
            image = "https://cdn.pixabay.com/photo/2017/11/10/15/04/steak-2936531_1280.jpg",
            chef = "Chef John",
            time = "20 min",
            rating = 4.0,
            ingredients = emptyList(),
        )
    }
    var savedRecipes by remember { mutableStateOf(recipes) }

    // 북마크를 누르면 목록에서 빠짐 (실제 앱에서 Room Flow가 하는 일을 흉내)
    SavedRecipesScreen(
        state = SavedRecipesUiState(result = SavedRecipesResult.Success(savedRecipes)),
        onAction = { action ->
            if (action is SavedRecipesAction.BookmarkClick) {
                savedRecipes = savedRecipes.filterNot { it.id == action.recipeId }
            }
        },
    )
}

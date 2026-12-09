package com.suwonsmartapp.recipeapp.recipe.presentation.search_recipes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import com.suwonsmartapp.recipeapp.R
import com.suwonsmartapp.recipeapp.core.presentation.component.input.SearchField
import com.suwonsmartapp.recipeapp.core.presentation.component.snackbar.AppSnackbarHost
import com.suwonsmartapp.recipeapp.core.presentation.theme.AppColors
import com.suwonsmartapp.recipeapp.core.presentation.theme.AppTextStyles
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Recipe
import com.suwonsmartapp.recipeapp.recipe.presentation.component.RecipeThumbnail
import com.suwonsmartapp.recipeapp.recipe.presentation.component.RecipeThumbnailStyle

// ViewModel과 연결하는 Root (상태를 가진 쪽)
@Composable
fun SearchRecipesScreenRoot(
    onBackClick: () -> Unit,
    viewModel: SearchRecipesScreenViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // 일회성 이벤트 수집 -> 스낵바와 화면 이동은 Root에서만 처리
    LaunchedEffect(viewModel.event) {
        viewModel.event.collect { event ->
            when (event) {
                SearchRecipesEvent.ShowFilterAppliedMessage -> snackbarHostState.showSnackbar("필터가 적용되었습니다")
                SearchRecipesEvent.ShowFilterCanceledMessage -> snackbarHostState.showSnackbar("필터가 취소되었습니다")
                SearchRecipesEvent.BackButtonClick -> onBackClick()
            }
        }
    }

    SearchRecipesScreen(
        state = state,
        // 모든 행동은 ViewModel로 (가로채는 곳 없음)
        onAction = viewModel::onAction,
        // 검색어가 있으면 Search Result, 없으면 Recent Search
        isSearching = state.query.isNotBlank(),
        snackbarHostState = snackbarHostState,
    )

    // 필터 하단 시트는 Screen 밖(Root)에 둠 -> Screen은 화면만 그려서 테스트/프리뷰가 쉬움
    // 표시 여부는 여전히 state가 결정
    if (state.isFilterSheetVisible) {
        FilterSearchBottomSheet(
            initialState = state.filter,
            onFilterClick = { filter ->
                viewModel.onAction(
                    SearchRecipesAction.FilterApplied(
                        time = filter.time,
                        minRate = filter.rate,
                        category = filter.category,
                    ),
                )
            },
            onDismissRequest = { viewModel.onAction(SearchRecipesAction.FilterDismissed) },
        )
    }
}

// 화면만 그리는 Screen (상태 없음)
@Composable
fun SearchRecipesScreen(
    state: SearchUiState,
    onAction: (SearchRecipesAction) -> Unit,
    isSearching: Boolean,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier,
        snackbarHost = { AppSnackbarHost(hostState = snackbarHostState) },
        containerColor = AppColors.white,
        contentWindowInsets = WindowInsets.safeDrawing, // 시스템 바/키보드 영역 피하기
    ) { innerPadding ->
        SearchRecipesContent(
            modifier = Modifier.padding(innerPadding),
            state = state,
            onAction = onAction,
            isSearching = isSearching,
        )
    }
}

@Composable
private fun SearchRecipesContent(
    state: SearchUiState,
    onAction: (SearchRecipesAction) -> Unit,
    isSearching: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppColors.white)
            .padding(horizontal = 30.dp),
    ) {
        // 헤더 (뒤로가기 + 타이틀)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(20.dp)
                    .clickable { onAction(SearchRecipesAction.BackClick) },
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "뒤로가기",
                tint = AppColors.black1,
            )
            Text(
                text = stringResource(R.string.search_recipes),
                color = AppColors.label,
                style = AppTextStyles.mediumTextBold,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(modifier = Modifier.height(17.dp))

        // 검색창 + 필터 버튼
        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SearchField(
                modifier = Modifier.weight(1f),
                value = state.query,
                onValueChange = { onAction(SearchRecipesAction.SearchKeywordChanged(it)) },
            )
            Spacer(modifier = Modifier.width(20.dp))
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = AppColors.primary100,
                        shape = RoundedCornerShape(10.dp),
                    )
                    .clickable { onAction(SearchRecipesAction.FilterClick) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    modifier = Modifier.size(20.dp),
                    imageVector = Icons.Filled.Tune,
                    contentDescription = "필터",
                    tint = AppColors.white,
                )
            }
        }
        Spacer(modifier = Modifier.height(20.dp))

        // 섹션 타이틀 (+ 검색 중이면 결과 개수)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = if (isSearching) "Search Result" else "Recent Search",
                color = AppColors.black1,
                style = AppTextStyles.normalTextBold,
            )
            // 결과 개수는 검색 성공했을 때만
            val result = state.result
            if (isSearching && result is SearchResult.Success) {
                Text(
                    text = "${result.recipes.size} results",
                    color = AppColors.gray3,
                    style = AppTextStyles.smallerTextRegular,
                )
            }
        }

        // 본문
        when (val result = state.result) {
            SearchResult.Loading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = AppColors.primary100)
            }

            is SearchResult.Error -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = result.message,
                    color = AppColors.gray3,
                    style = AppTextStyles.normalTextRegular,
                )
            }

            is SearchResult.Success -> RecipeGrid(recipes = result.recipes)
        }
    }
}

@Composable
private fun RecipeGrid(
    recipes: List<Recipe>,
) {
    // 2열 그리드 (칸 너비는 균등 분배, 간격 15)
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(vertical = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(15.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp),
    ) {
        items(
            items = recipes,
            key = { it.id }, // 동일한 key면 skip
        ) { recipe ->
            RecipeThumbnail(
                recipe = recipe,
                modifier = Modifier.aspectRatio(1f), // 칸 너비에 맞춘 정사각형
                style = RecipeThumbnailStyle.Small,
            )
        }
    }
}

private val previewRecipes = List(6) { index ->
    Recipe(
        id = index.toLong() + 1,
        category = "Indian",
        name = if (index % 2 == 0) "Traditional spare ribs baked" else "Lamb chops with fruity couscous and mint",
        image = "https://cdn.pixabay.com/photo/2017/11/10/15/04/steak-2936531_1280.jpg",
        chef = if (index % 2 == 0) "Chef John" else "Spicy Nelly",
        time = "20 min",
        rating = 4.0,
        ingredients = emptyList(),
    )
}

@Preview(showBackground = true, name = "Search")
@Composable
private fun SearchRecipesScreenPreview() {
    SearchRecipesScreen(
        state = SearchUiState(result = SearchResult.Success(previewRecipes)),
        onAction = {},
        isSearching = false,
    )
}

@Preview(showBackground = true, name = "Search Result")
@Composable
private fun SearchRecipesScreenResultPreview() {
    var query by remember { mutableStateOf("ribs") }

    SearchRecipesScreen(
        state = SearchUiState(
            query = query,
            result = SearchResult.Success(
                previewRecipes.filter { it.name.contains(query, ignoreCase = true) },
            ),
        ),
        onAction = { action ->
            if (action is SearchRecipesAction.SearchKeywordChanged) query = action.query
        },
        isSearching = query.isNotBlank(),
    )
}

// 스낵바가 뜬 화면 (Interactive 모드나 기기에서 실행하면 보임)
@Preview(showBackground = true, name = "Snackbar")
@Composable
private fun SearchRecipesScreenSnackbarPreview() {
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        snackbarHostState.showSnackbar("필터가 적용되었습니다")
    }

    SearchRecipesScreen(
        state = SearchUiState(result = SearchResult.Success(previewRecipes)),
        onAction = {},
        isSearching = false,
        snackbarHostState = snackbarHostState,
    )
}

@Preview(showBackground = true, name = "Loading")
@Composable
private fun SearchRecipesScreenLoadingPreview() {
    SearchRecipesScreen(
        state = SearchUiState(result = SearchResult.Loading),
        onAction = {},
        isSearching = false,
    )
}

@Preview(showBackground = true, name = "Error")
@Composable
private fun SearchRecipesScreenErrorPreview() {
    SearchRecipesScreen(
        state = SearchUiState(result = SearchResult.Error("서버 문제")),
        onAction = {},
        isSearching = false,
    )
}

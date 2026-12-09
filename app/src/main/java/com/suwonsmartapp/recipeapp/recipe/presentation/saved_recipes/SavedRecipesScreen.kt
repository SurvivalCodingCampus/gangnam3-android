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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.suwonsmartapp.recipeapp.R
import com.suwonsmartapp.recipeapp.core.presentation.component.snackbar.AppSnackbarHost
import com.suwonsmartapp.recipeapp.core.presentation.theme.AppColors
import com.suwonsmartapp.recipeapp.core.presentation.theme.AppTextStyles
import com.suwonsmartapp.recipeapp.core.presentation.util.UiText
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Recipe
import com.suwonsmartapp.recipeapp.recipe.presentation.component.RecipeThumbnail
import com.suwonsmartapp.recipeapp.recipe.presentation.component.RecipeTimeBookmark

// state + onAction만 받는 Screen (Preview 가능)
@Composable
fun SavedRecipesScreen(
    state: SavedRecipesState,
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

@Composable
private fun SavedRecipesContent(
    state: SavedRecipesState,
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
                    text = result.message.asString(),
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
                    .clickable { onAction(SavedRecipesAction.OnRecipeClick(recipe.id)) },
            ) {
                // 우측하단: 시간, 북마크
                RecipeTimeBookmark(
                    time = recipe.time,
                    // 저장 목록에 있는 건 전부 북마크된 레시피
                    isBookmarked = true,
                    onBookmarkClick = { onAction(SavedRecipesAction.OnBookmarkClick(recipe.id)) },
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Loading")
@Composable
private fun SavedRecipesScreenLoadingPreview() {
    SavedRecipesScreen(
        state = SavedRecipesState(result = SavedRecipesResult.Loading),
        onAction = {},
    )
}

@Preview(showBackground = true, name = "Error")
@Composable
private fun SavedRecipesScreenErrorPreview() {
    SavedRecipesScreen(
        state = SavedRecipesState(result = SavedRecipesResult.Error(UiText.StringResource(R.string.error_server))),
        onAction = {},
    )
}

// Interactive 모드에서 북마크를 누르면 목록에서 빠짐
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
        state = SavedRecipesState(result = SavedRecipesResult.Success(savedRecipes)),
        onAction = { action ->
            if (action is SavedRecipesAction.OnBookmarkClick) {
                savedRecipes = savedRecipes.filterNot { it.id == action.recipeId }
            }
        },
    )
}

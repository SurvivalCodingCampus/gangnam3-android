package com.suwonsmartapp.recipeapp.recipe.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import coil3.compose.AsyncImage
import com.suwonsmartapp.recipeapp.core.presentation.component.input.SearchField
import com.suwonsmartapp.recipeapp.core.presentation.component.tab.Tabs
import com.suwonsmartapp.recipeapp.core.presentation.theme.AppColors
import com.suwonsmartapp.recipeapp.core.presentation.theme.AppTextStyles
import com.suwonsmartapp.recipeapp.profile.domain.entities.User
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Recipe
import com.suwonsmartapp.recipeapp.recipe.presentation.component.DishCard
import com.suwonsmartapp.recipeapp.recipe.presentation.model.FilterCategory
import kotlin.collections.setOf

// 카드 높이 (Figma: Dishes 231) — 로딩/에러 때도 같은 자리를 차지하게
private val DishRowHeight = 231.dp

// ViewModel과 연결하는 Root (상태를 가진 쪽)
@Composable
fun HomeScreenRoot(
    onSearchClick: () -> Unit,
    viewModel: HomeScreenViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    HomeScreen(
        state = state,
        onSearchClick = onSearchClick,
        onFilterClick = {},
        onSelectCategory = { category -> viewModel.onSelectCategory(category) },
        onBookmarkClick = { recipe -> viewModel.onBookmarkClick(recipe) },
        // 불러온 레시피는 전부 북마크된 상태 -> 해제 목록에 없으면 북마크
        isBookmarked = { recipe -> recipe.id !in state.unbookmarkedIds },
    )
}

// 화면만 그리는 Screen (상태 없음)
@Composable
fun HomeScreen(
    state: HomeUiState,
    onSearchClick: () -> Unit,
    onFilterClick: () -> Unit,
    onSelectCategory: (FilterCategory) -> Unit,
    onBookmarkClick: (Recipe) -> Unit,
    isBookmarked: (Recipe) -> Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppColors.white),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .safeDrawingPadding(),
        ) {
            // 헤더 (인사말 + 프로필)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = 20.dp,
                        start = 30.dp,
                        end = 30.dp,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hello ${state.user?.name.orEmpty()}",
                        color = AppColors.black1,
                        style = AppTextStyles.largeTextBold,
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = "What are you cooking today?",
                        color = AppColors.gray3,
                        style = AppTextStyles.smallerTextRegular,
                    )
                }
                AsyncImage(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AppColors.gray4),
                    model = state.user?.profileUrl,
                    contentDescription = "프로필",
                    contentScale = ContentScale.Crop,
                    // 불러오는 중이거나 실패하거나 유저가 없으면 회색
                    placeholder = ColorPainter(AppColors.gray4),
                    error = ColorPainter(AppColors.gray4),
                    fallback = ColorPainter(AppColors.gray4),
                )
            }
            Spacer(modifier = Modifier.height(30.dp))

            // 검색창 + 필터 버튼
            // 검색창 + 필터 버튼ㅇ
            Row(
                modifier = Modifier.padding(horizontal = 30.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // 홈에서는 입력하지 않고 검색 화면으로 이동만 함
                Box(modifier = Modifier.weight(1f)) {
                    SearchField(
                        modifier = Modifier.fillMaxWidth(),
                        value = "",
                        onValueChange = {},
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onSearchClick),
                    )
                }
                Spacer(modifier = Modifier.width(20.dp))
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            color = AppColors.primary100,
                            shape = RoundedCornerShape(10.dp),
                        )
                        .clickable(onClick = onFilterClick),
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
            Spacer(modifier = Modifier.height(15.dp))

            // 카테고리 탭 (가로 스크롤)
            CategoryTabs(
                selectedCategory = state.selectedCategory,
                onSelectCategory = onSelectCategory,
            )
            Spacer(modifier = Modifier.height(25.dp))

            // 요리 카드 목록
            when (val result = state.result) {
                HomeResult.Loading -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(DishRowHeight),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = AppColors.primary100)
                }

                is HomeResult.Error -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(DishRowHeight),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = result.message,
                        color = AppColors.gray3,
                        style = AppTextStyles.normalTextRegular,
                    )
                }

                is HomeResult.Success -> DishRow(
                    recipes = result.recipes,
                    isBookmarked = isBookmarked,
                    onBookmarkClick = onBookmarkClick,
                )
            }
        }
    }
}

@Composable
private fun CategoryTabs(
    selectedCategory: FilterCategory,
    onSelectCategory: (FilterCategory) -> Unit,
) {
    // 가로 스크롤 안에 넣으면 FlowRow가 줄바꿈 없이 한 줄로 그려짐
    Tabs(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 30.dp),
        items = FilterCategory.entries,
        selectedItem = selectedCategory,
        onValueChange = onSelectCategory,
        itemLabel = { it.label },
        horizontalArrangement = Arrangement.spacedBy(space = 0.dp),
        showBorder = false,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 7.dp),
        tabContent = { category, contentColor ->
            Text(
                text = category.label,
                color = contentColor,
                style = AppTextStyles.smallerTextBold,
            )
        },
    )
}

@Composable
private fun DishRow(
    recipes: List<Recipe>,
    isBookmarked: (Recipe) -> Boolean,
    onBookmarkClick: (Recipe) -> Unit,
) {
    if (recipes.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(DishRowHeight),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "No recipes",
                color = AppColors.gray3,
                style = AppTextStyles.normalTextRegular,
            )
        }
        return
    }

    LazyRow(
        contentPadding = PaddingValues(horizontal = 30.dp),
        horizontalArrangement = Arrangement.spacedBy(15.dp),
    ) {
        items(
            items = recipes,
            key = { it.id },
        ) { recipe ->
            DishCard(
                recipe = recipe,
                isBookmarked = isBookmarked(recipe),
                onBookmarkClick = { onBookmarkClick(recipe) },
            )
        }
    }
}

private val previewUser = User(
    name = "Jega",
    profileUrl = "",
)

@Preview(showBackground = true, name = "Home")
@Composable
private fun HomeScreenPreview() {
    val previewRecipes = listOf(
        "Classic Greek Salad" to 4.5,
        "Crunchy Nut Coleslaw" to 3.5,
        "Shrimp Chicken Andouille Sausage Jambalaya" to 3.0,
        "Barbecue Chicken Jollof Rice" to 4.5,
        "Portuguese Piri Piri Chicken" to 4.5,
    ).mapIndexed { index, (name, rating) ->
        Recipe(
            id = index.toLong() + 1,
            category = "Indian",
            name = name,
            image = "https://cdn.pixabay.com/photo/2017/11/10/15/04/steak-2936531_1280.jpg",
            chef = "Chef John",
            time = if (index == 0) "15 Mins" else "10 Mins",
            rating = rating,
            ingredients = emptyList(),
        )
    }

    var state by remember {
        mutableStateOf(
            HomeUiState(
                user = previewUser,
                result = HomeResult.Success(previewRecipes),
            )
        )
    }
    HomeScreen(
        state = state,
        onSearchClick = {},
        onFilterClick = {},
        onSelectCategory = { state = state.copy(selectedCategory = it) },
        onBookmarkClick = { recipe ->
            val ids = state.unbookmarkedIds
            state = state.copy(
                unbookmarkedIds = if (recipe.id in ids) ids - recipe.id else ids + recipe.id,
            )
        },
        isBookmarked = { recipe -> recipe.id !in state.unbookmarkedIds },
    )
}

@Preview(showBackground = true, name = "Loading")
@Composable
private fun HomeScreenLoadingPreview() {
    HomeScreen(
        state = HomeUiState(user = previewUser, result = HomeResult.Loading),
        onSearchClick = {},
        onFilterClick = {},
        onSelectCategory = {},
        onBookmarkClick = {},
        isBookmarked = { true },
    )
}

@Preview(showBackground = true, name = "Error")
@Composable
private fun HomeScreenErrorPreview() {
    HomeScreen(
        state = HomeUiState(user = previewUser, result = HomeResult.Error("서버 문제")),
        onSearchClick = {},
        onFilterClick = {},
        onSelectCategory = {},
        onBookmarkClick = {},
        isBookmarked = { true },
    )
}

package com.suwonsmartapp.recipeapp.presentation.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.suwonsmartapp.recipeapp.R
import com.suwonsmartapp.recipeapp.domain.model.Recipe
import com.suwonsmartapp.recipeapp.domain.model.RecipeCategory as DataRecipeCategory
import com.suwonsmartapp.recipeapp.domain.model.UserSummary
import com.suwonsmartapp.recipeapp.ui.AppColors
import com.suwonsmartapp.recipeapp.ui.AppTextStyles

@Composable
fun HomeScreen(
    state: HomeState,
    onSelectCategory: (RecipeCategory) -> Unit,
    onBookmarkClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    onRecipeClick: (String) -> Unit = {},
    onSearchClick: () -> Unit = {},
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding(),
    ) {
        // 디자인은 폭 375 기준이다
        // 화면 폭에 맞춰 dp 와 sp 를 같은 비율로 키우거나 줄여서
        // 어느 기기에서도 디자인과 같은 비율로 보이게 한다 (카드 2장이 가득 차고 3번째가 살짝 보인다)
        val scale = (maxWidth / DESIGN_WIDTH).coerceIn(MIN_SCALE, MAX_SCALE)
        val density = LocalDensity.current
        val scaledDensity = Density(
            density = density.density * scale,
            fontScale = density.fontScale,
        )
        // 화면 높이를 바뀐 dp 기준으로 환산한 값
        val screenHeight = maxHeight / scale

        CompositionLocalProvider(LocalDensity provides scaledDensity) {
            HomeContent(
                state = state,
                minHeight = screenHeight,
                onSelectCategory = onSelectCategory,
                onBookmarkClick = onBookmarkClick,
                onRecipeClick = onRecipeClick,
                onSearchClick = onSearchClick,
            )
        }
    }
}

// 이 안의 dp 값은 모두 디자인(폭 375)에 적힌 값 그대로다
@Composable
private fun HomeContent(
    state: HomeState,
    minHeight: Dp,
    onSelectCategory: (RecipeCategory) -> Unit,
    onBookmarkClick: (String) -> Unit,
    onRecipeClick: (String) -> Unit,
    onSearchClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            // 화면이 짧으면 스크롤, 길면 최소한 화면 높이만큼 차지한다
            .verticalScroll(state = rememberScrollState())
            .heightIn(min = minHeight)
            .padding(top = 20.dp, bottom = 10.dp),
        // 디자인보다 세로로 긴 화면에서는 남는 높이를 영역 사이에 똑같이 나눈다
        // 그래서 New Recipes 는 항상 네비게이션바 바로 위에 온다
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // 인사말 + 검색창 : 한 덩어리로 묶어서 사이 간격을 30 으로 고정한다
        // (SpaceBetween 이 둘 사이에 남는 높이를 넣지 못하게 한다)
        Column {
            // 인사말, 프로필
            Row(
                modifier = Modifier.padding(horizontal = SCREEN_PADDING),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(weight = 1f)) {
                    Text(
                        text = stringResource(id = R.string.home_hello, state.userName),
                        style = AppTextStyles.largeTextBold,
                        color = AppColors.black1,
                    )
                    Spacer(modifier = Modifier.height(height = 5.dp))
                    Text(
                        text = stringResource(id = R.string.home_greeting),
                        style = AppTextStyles.smallerTextRegular,
                        color = AppColors.gray3,
                    )
                }
                Image(
                    modifier = Modifier
                        .size(size = 40.dp)
                        .clip(shape = RoundedCornerShape(size = 10.dp))
                        .background(color = AppColors.secondary40),
                    painter = painterResource(id = R.drawable.icon_profile),
                    contentDescription = stringResource(id = R.string.home_profile),
                    contentScale = ContentScale.Crop,
                )
            }

            Spacer(modifier = Modifier.height(height = 30.dp))

            // 검색창, 필터 버튼
            Row(
                modifier = Modifier.padding(horizontal = SCREEN_PADDING),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .weight(weight = 1f)
                        .height(height = 40.dp)
                        .clip(shape = RoundedCornerShape(size = 10.dp))
                        // 검색창은 입력창이 아니라 검색 화면으로 가는 버튼이다
                        .clickable(onClick = onSearchClick)
                        .border(
                            width = 1.dp,
                            color = AppColors.gray4,
                            shape = RoundedCornerShape(size = 10.dp),
                        )
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_search),
                        contentDescription = null,
                        tint = AppColors.gray4,
                    )
                    Spacer(modifier = Modifier.width(width = 10.dp))
                    Text(
                        text = stringResource(id = R.string.search_recipes_placeholder),
                        style = AppTextStyles.smallerTextRegular,
                        color = AppColors.gray4,
                    )
                }
                Spacer(modifier = Modifier.width(width = 20.dp))
                Icon(
                    modifier = Modifier
                        .size(size = 40.dp)
                        .clip(shape = RoundedCornerShape(size = 10.dp))
                        .background(color = AppColors.primary100)
                        .padding(all = 10.dp),
                    painter = painterResource(R.drawable.ic_setting),
                    contentDescription = stringResource(id = R.string.search_recipes_filter),
                    tint = AppColors.white,
                )
            }
        }

        // 카테고리 탭
        Column {
            Spacer(modifier = Modifier.height(height = 25.dp))
            RecipeCategorySelector(
                modifier = Modifier.fillMaxWidth(),
                selectedCategory = state.selectedCategory,
                onSelectCategory = onSelectCategory,
                contentPadding = PaddingValues(horizontal = SCREEN_PADDING),
            )
        }

        // 레시피 카드
        Column {
            Spacer(modifier = Modifier.height(height = 25.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = SCREEN_PADDING),
                horizontalArrangement = Arrangement.spacedBy(space = CARD_SPACING),
            ) {
                items(
                    items = state.filteredRecipes,
                    key = { it.id },
                ) { recipe ->
                    HomeRecipeCard(
                        modifier = Modifier
                            .width(width = 150.dp)
                            .height(height = 231.dp)
                            .clickable { onRecipeClick(recipe.id) },
                        recipe = recipe,
                        isBookmarked = recipe.id in state.bookmarkedIds,
                        onBookmarkClick = { onBookmarkClick(recipe.id) },
                    )
                }
            }
        }

        // New Recipes
        Column {
            Spacer(modifier = Modifier.height(height = 20.dp))
            Text(
                modifier = Modifier.padding(horizontal = SCREEN_PADDING),
                text = stringResource(id = R.string.home_new_recipes),
                style = AppTextStyles.normalTextBold,
                color = AppColors.black1,
            )
            // New Recipes 텍스트와 카드 사이 간격
            Spacer(modifier = Modifier.height(height = 20.dp))
            LazyRow(
                // 아래쪽 여백은 카드 그림자가 잘리지 않게 하기 위한 것
                contentPadding = PaddingValues(
                    start = SCREEN_PADDING,
                    end = SCREEN_PADDING,
                    bottom = 10.dp,
                ),
                horizontalArrangement = Arrangement.spacedBy(space = CARD_SPACING),
            ) {
                items(
                    items = state.newRecipes,
                    key = { it.id },
                ) { recipe ->
                    NewRecipeCard(
                        modifier = Modifier
                            .width(width = 251.dp)
                            .clickable { onRecipeClick(recipe.id) },
                        recipe = recipe,
                    )
                }
            }
        }
    }
}

// 디자인 화면 폭
private val DESIGN_WIDTH = 375.dp

// 태블릿처럼 아주 넓은 화면에서 지나치게 커지지 않게 한다
private const val MIN_SCALE = 0.8f
private const val MAX_SCALE = 1.4f

private val SCREEN_PADDING = 30.dp
private val CARD_SPACING = 15.dp

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    val recipe = Recipe(
        id = "1",
        category = DataRecipeCategory.INDIAN,
        title = "Classic Greek Salad",
        imageUrl = "",
        videoUrl = "",
        chef = UserSummary(id = "chef", name = "Chef John", profileImageUrl = "", location = ""),
        cookingTimeMinutes = 15,
        reviewCount = 0,
        createAt = 0L,
        rating = 4.5,
    )
    HomeScreen(
        state = HomeState(
            recipes = listOf(recipe, recipe.copy(id = "2", title = "Crunchy Nut Coleslaw", rating = 3.5)),
            bookmarkedIds = setOf("1"),
        ),
        onSelectCategory = {},
        onBookmarkClick = {},
        onRecipeClick = {},
    )
}
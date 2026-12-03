package com.suwonsmartapp.recipeapp.presentation.ingredient

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.outlined.RoomService
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.rememberAsyncImagePainter
import com.suwonsmartapp.recipeapp.R
import com.suwonsmartapp.recipeapp.RecipeApplication
import com.suwonsmartapp.recipeapp.domain.model.Ingredient
import com.suwonsmartapp.recipeapp.domain.model.Recipe
import com.suwonsmartapp.recipeapp.domain.model.RecipeCategory
import com.suwonsmartapp.recipeapp.domain.model.UserSummary
import com.suwonsmartapp.recipeapp.presentation.component.buttons.SmallButton
import com.suwonsmartapp.recipeapp.presentation.component.cards.CircleBookmarkButton
import com.suwonsmartapp.recipeapp.presentation.component.cards.CookingTimeLabel
import com.suwonsmartapp.recipeapp.presentation.component.cards.RatingBadge
import com.suwonsmartapp.recipeapp.presentation.component.items.IngredientItem
import com.suwonsmartapp.recipeapp.presentation.component.navigation.Tabs
import com.suwonsmartapp.recipeapp.ui.AppColors
import com.suwonsmartapp.recipeapp.ui.AppTextStyles

@Composable
fun IngredientRoot(recipeId: String, onBackClick: () -> Unit) {
    val application = LocalContext.current.applicationContext as RecipeApplication
    val repository = application.recipeRepository
    val bookmarkRepository = application.bookmarkRepository

    val recipes by produceState<List<Recipe>?>(initialValue = null, repository, recipeId) {
        value = repository.getRecipes()
    }
    // 북마크는 Home, Search, Saved 화면과 같은 저장소를 쓴다
    val bookmarkedIds by bookmarkRepository.bookmarkedIds.collectAsStateWithLifecycle()

    IngredientScreen(
        recipe = recipes?.firstOrNull { it.id == recipeId },
        isLoading = recipes == null,
        isBookmarked = recipeId in bookmarkedIds,
        onBackClick = onBackClick,
        onBookmarkClick = { bookmarkRepository.toggle(recipeId) },
    )
}

@Composable
fun IngredientScreen(
    recipe: Recipe?,
    isLoading: Boolean,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    isBookmarked: Boolean = false,
    onBookmarkClick: () -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = AppColors.white)
            .safeDrawingPadding(),
    ) {
        // 상단 바 : 뒤로가기, 더보기
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 30.dp, end = 30.dp, top = 10.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                modifier = Modifier
                    .size(size = 24.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onBackClick,
                    ),
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(id = R.string.ingredient_back),
                tint = AppColors.black1,
            )
            Icon(
                modifier = Modifier.size(size = 24.dp),
                imageVector = Icons.Filled.MoreHoriz,
                contentDescription = stringResource(id = R.string.ingredient_more),
                tint = AppColors.black1,
            )
        }

        when {
            isLoading -> CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                color = AppColors.primary100,
            )

            recipe == null -> Text(
                modifier = Modifier.padding(horizontal = 30.dp),
                text = "레시피를 찾을 수 없습니다.",
            )

            else -> IngredientContent(
                recipe = recipe,
                isBookmarked = isBookmarked,
                onBookmarkClick = onBookmarkClick,
            )
        }
    }
}

@Composable
private fun IngredientContent(
    recipe: Recipe,
    isBookmarked: Boolean,
    onBookmarkClick: () -> Unit,
) {
    // 0 : Ingrident, 1 : Procedure
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    // 사진부터 재료 목록까지 함께 스크롤된다
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 20.dp),
    ) {
        item {
            RecipeHeader(
                recipe = recipe,
                isBookmarked = isBookmarked,
                onBookmarkClick = onBookmarkClick,
            )
        }
        item {
            Spacer(modifier = Modifier.height(height = 8.dp))
            Tabs(
                modifier = Modifier.fillMaxWidth(),
                labels = listOf(
                    stringResource(id = R.string.ingredient_tab_ingredient),
                    stringResource(id = R.string.ingredient_tab_procedure),
                ),
                selectedIndex = selectedTab,
                onValueChange = { selectedTab = it },
            )
        }
        if (selectedTab == 0) {
            item {
                Spacer(modifier = Modifier.height(height = 22.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 30.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        modifier = Modifier.size(size = 17.dp),
                        imageVector = Icons.Outlined.RoomService,
                        contentDescription = null,
                        tint = AppColors.gray3,
                    )
                    Spacer(modifier = Modifier.width(width = 5.dp))
                    Text(
                        modifier = Modifier.weight(weight = 1f),
                        text = stringResource(id = R.string.ingredient_serve, SERVE_COUNT),
                        style = AppTextStyles.smallerTextRegular,
                        color = AppColors.gray3,
                    )
                    Text(
                        text = stringResource(
                            id = R.string.ingredient_items,
                            recipe.ingredients.size,
                        ),
                        style = AppTextStyles.smallerTextRegular,
                        color = AppColors.gray3,
                    )
                }
                Spacer(modifier = Modifier.height(height = 24.dp))
            }
            if (recipe.ingredients.isEmpty()) {
                item {
                    Text(
                        modifier = Modifier.padding(horizontal = 30.dp),
                        text = "등록된 재료가 없습니다.",
                    )
                }
            }
            items(items = recipe.ingredients) { ingredient ->
                IngredientItem(
                    modifier = Modifier.padding(start = 30.dp, end = 30.dp, bottom = 10.dp),
                    ingredient = ingredient,
                )
            }
        }
    }
}

// 음식 사진, 제목과 리뷰 수, 셰프 정보
@Composable
private fun RecipeHeader(
    recipe: Recipe,
    isBookmarked: Boolean,
    onBookmarkClick: () -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 30.dp)) {
        // 음식 사진 (별점, 조리 시간, 북마크가 사진 위에 올라간다)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                // 디자인 : 315 x 150 (화면이 넓어져도 같은 비율을 유지한다)
                .aspectRatio(ratio = 315f / 150f)
                .clip(shape = RoundedCornerShape(size = 10.dp)),
        ) {
            Image(
                modifier = Modifier.fillMaxSize(),
                painter = rememberAsyncImagePainter(
                    model = recipe.imageUrl,
                    placeholder = painterResource(id = R.drawable.traditional_spare_ribs_baked),
                    error = painterResource(id = R.drawable.traditional_spare_ribs_baked),
                ),
                contentDescription = recipe.title,
                contentScale = ContentScale.Crop,
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                AppColors.black1.copy(alpha = 0f),
                                AppColors.black1,
                            ),
                        ),
                    ),
            )
            RatingBadge(
                modifier = Modifier
                    .align(alignment = Alignment.TopEnd)
                    .padding(all = 10.dp),
                rating = recipe.rating,
            )
            Row(
                modifier = Modifier
                    .align(alignment = Alignment.BottomEnd)
                    .padding(all = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(space = 10.dp),
            ) {
                CookingTimeLabel(cookingTimeMinutes = recipe.cookingTimeMinutes)
                CircleBookmarkButton(
                    isBookmarked = isBookmarked,
                    onBookmarkClick = onBookmarkClick,
                )
            }
        }

        Spacer(modifier = Modifier.height(height = 10.dp))

        // 제목, 리뷰 수
        Row(modifier = Modifier.padding(horizontal = 5.dp)) {
            Text(
                modifier = Modifier
                    .weight(weight = 1f)
                    .padding(end = 20.dp),
                text = recipe.title,
                style = AppTextStyles.smallTextBold,
                color = AppColors.black1,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(
                    id = R.string.ingredient_reviews,
                    recipe.reviewCount.toShortCount(),
                ),
                style = AppTextStyles.smallTextRegular,
                color = AppColors.gray3,
            )
        }

        Spacer(modifier = Modifier.height(height = 10.dp))

        // 셰프 사진, 이름, 지역, Follow 버튼
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                modifier = Modifier
                    .size(size = 40.dp)
                    .clip(shape = CircleShape),
                painter = rememberAsyncImagePainter(
                    model = recipe.chef.profileImageUrl,
                    placeholder = painterResource(id = R.drawable.icon_profile),
                    error = painterResource(id = R.drawable.icon_profile),
                ),
                contentDescription = null,
                contentScale = ContentScale.Crop,
            )
            Spacer(modifier = Modifier.width(width = 10.dp))
            Column(modifier = Modifier.weight(weight = 1f)) {
                Text(
                    text = recipe.chef.name,
                    style = AppTextStyles.smallTextBold,
                    color = AppColors.black1,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        modifier = Modifier.size(size = 17.dp),
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = AppColors.primary80,
                    )
                    Spacer(modifier = Modifier.width(width = 1.dp))
                    Text(
                        text = recipe.chef.location,
                        style = AppTextStyles.smallerTextRegular,
                        color = AppColors.gray3,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(modifier = Modifier.width(width = 10.dp))
            SmallButton(
                modifier = Modifier.width(width = 85.dp),
                text = stringResource(id = R.string.ingredient_follow),
                onClick = {},
            )
        }
    }
}

// 13000 -> "13k", 250 -> "250"
private fun Int.toShortCount(): String = if (this >= 1000) "${this / 1000}k" else toString()

// Recipe 에 인분 정보가 없어서 디자인의 값(1)을 쓴다
private const val SERVE_COUNT = 1

@Preview(showBackground = true)
@Composable
private fun IngredientScreenPreview() {
    IngredientScreen(
        recipe = Recipe(
            id = "1",
            title = "Spicy chicken burger with French fries",
            imageUrl = "",
            videoUrl = "",
            chef = UserSummary(
                id = "chef",
                name = "Laura wilson",
                profileImageUrl = "",
                location = "Lagos, Nigeria",
            ),
            category = RecipeCategory.UNKNOWN,
            reviewCount = 13000,
            cookingTimeMinutes = 20,
            createAt = 0L,
            rating = 4.0,
            ingredients = listOf(
                Ingredient(name = "Tomatos", imageUrl = "", grams = 500, description = ""),
                Ingredient(name = "Cabbage", imageUrl = "", grams = 300, description = ""),
                Ingredient(name = "Taco", imageUrl = "", grams = 300, description = ""),
                Ingredient(name = "Slice Bread", imageUrl = "", grams = 300, description = ""),
            ),
        ),
        isLoading = false,
        onBackClick = {},
    )
}

package com.suwonsmartapp.recipeapp.recipe.presentation.recipe_detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import com.suwonsmartapp.recipeapp.R
import com.suwonsmartapp.recipeapp.core.presentation.component.button.AppButton
import com.suwonsmartapp.recipeapp.core.presentation.component.button.ButtonSize
import com.suwonsmartapp.recipeapp.core.presentation.component.tab.Tabs
import com.suwonsmartapp.recipeapp.core.presentation.theme.AppColors
import com.suwonsmartapp.recipeapp.core.presentation.theme.AppTextStyles
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Ingredient
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Procedure
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Recipe
import com.suwonsmartapp.recipeapp.recipe.domain.entities.RecipeDetails
import com.suwonsmartapp.recipeapp.recipe.domain.entities.RecipeIngredient
import com.suwonsmartapp.recipeapp.recipe.presentation.component.IngredientItem
import com.suwonsmartapp.recipeapp.recipe.presentation.component.ProcedureItem
import com.suwonsmartapp.recipeapp.recipe.presentation.component.RecipeThumbnail
import com.suwonsmartapp.recipeapp.recipe.presentation.component.RecipeTimeBookmark

// 상세 화면 탭
enum class RecipeDetailTab(val label: String) {
    Ingredient("Ingredient"),
    Procedure("Procedure"),
}

// ViewModel과 연결하는 Root (상태를 가진 쪽)
@Composable
fun RecipeDetailScreenRoot(
    recipeId: Long,
    onBackClick: () -> Unit,
    viewModel: RecipeDetailScreenViewModel
        = koinViewModel { parametersOf(recipeId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // 선택된 탭은 UI 상태 -> ViewModel로 보내지 않고 Root에서 보관 (회전해도 유지)
    var selectedTab by rememberSaveable { mutableStateOf(RecipeDetailTab.Ingredient) }
    // 13000 -> "13k" 같은 표시용 변환도 Root에서
    val reviewCountText = (state as? RecipeDetailState.Success)
        ?.let { formatReviewCount(it.details.recipe.reviewCount) }
        .orEmpty()

    RecipeDetailScreen(
        state = state,
        onBackClick = onBackClick,
        selectedTab = selectedTab,
        onTabChange = { selectedTab = it },
        reviewCountText = reviewCountText,
    )
}

// 화면만 그리는 Screen (상태 없음)
@Composable
fun RecipeDetailScreen(
    state: RecipeDetailState,
    onBackClick: () -> Unit,
    selectedTab: RecipeDetailTab,
    onTabChange: (RecipeDetailTab) -> Unit,
    reviewCountText: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppColors.white)
            .safeDrawingPadding()
            .padding(horizontal = 30.dp),
    ) {
        // 상단: 뒤로가기, 더보기
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                modifier = Modifier
                    .size(20.dp)
                    .clickable(onClick = onBackClick),
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "뒤로가기",
                tint = AppColors.black2,
            )
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                modifier = Modifier.size(24.dp),
                imageVector = Icons.Filled.MoreHoriz,
                contentDescription = "더보기",
                tint = AppColors.black2,
            )
        }

        when (state) {
            RecipeDetailState.Loading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = AppColors.primary100)
            }

            is RecipeDetailState.Error -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = state.errorMessage,
                    color = AppColors.gray3,
                    style = AppTextStyles.normalTextRegular,
                )
            }

            is RecipeDetailState.Success -> RecipeDetailContent(
                details = state.details,
                selectedTab = selectedTab,
                onTabChange = onTabChange,
                reviewCountText = reviewCountText,
            )
        }
    }
}

@Composable
private fun RecipeDetailContent(
    details: RecipeDetails,
    selectedTab: RecipeDetailTab,
    onTabChange: (RecipeDetailTab) -> Unit,
    reviewCountText: String,
) {
    val recipe = details.recipe

    Column {
        // 썸네일: 좌측하단은 비우고, 우측하단에 시간/북마크
        RecipeThumbnail(
            recipe = recipe,
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            bottomStart = null,
        ) {
            // 북마크 클릭 처리는 안 함
            RecipeTimeBookmark(
                time = recipe.time,
                isBookmarked = false,
                onBookmarkClick = {},
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        // 제목 + 리뷰 수
        Row(
            modifier = Modifier.padding(horizontal = 5.dp),
        ) {
            Text(
                modifier = Modifier.width(194.dp),
                text = recipe.name,
                color = AppColors.black1,
                style = AppTextStyles.smallTextBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "($reviewCountText Reviews)",
                color = AppColors.gray3,
                style = AppTextStyles.smallTextRegular,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        // 셰프 정보 + 팔로우
        CreatorProfile(
            chef = recipe.chef,
            chefImage = recipe.chefImage,
            chefLocation = recipe.chefLocation,
        )
        Spacer(modifier = Modifier.height(10.dp))

        // Ingredient / Procedure 탭
        Tabs(
            modifier = Modifier.padding(vertical = 12.dp),
            items = RecipeDetailTab.entries,
            selectedItem = selectedTab,
            onValueChange = onTabChange,
            itemLabel = { it.label },
            horizontalArrangement = Arrangement.spacedBy(15.dp),
            showBorder = false,
            contentPadding = PaddingValues(vertical = 8.dp),
            tabContent = { tab, contentColor ->
                Text(
                    modifier = Modifier.width(150.dp),
                    text = tab.label,
                    color = contentColor,
                    style = AppTextStyles.smallerTextBold,
                    textAlign = TextAlign.Center,
                )
            },
        )
        Spacer(modifier = Modifier.height(10.dp))

        when (selectedTab) {
            RecipeDetailTab.Ingredient -> IngredientList(serve = recipe.serve, ingredients = details.ingredients)
            RecipeDetailTab.Procedure -> ProcedureList(serve = recipe.serve, procedures = details.procedures)
        }
    }
}

@Composable
private fun CreatorProfile(
    chef: String,
    chefImage: String,
    chefLocation: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 셰프 프로필 사진 (로딩 중/실패하면 기본 아바타)
        AsyncImage(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape),
            model = chefImage,
            contentDescription = chef,
            contentScale = ContentScale.Crop,
            placeholder = painterResource(id = R.drawable.profile_avatar),
            error = painterResource(id = R.drawable.profile_avatar),
        )
        Spacer(modifier = Modifier.width(10.dp))

        Column {
            Text(
                text = chef,
                color = AppColors.label,
                style = AppTextStyles.smallTextBold,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    modifier = Modifier.size(17.dp),
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = "위치",
                    tint = AppColors.primary80,
                )
                Spacer(modifier = Modifier.width(1.dp))
                Text(
                    text = chefLocation,
                    color = AppColors.gray3,
                    style = AppTextStyles.smallerTextRegular,
                )
            }
        }
        Spacer(modifier = Modifier.weight(1f))

        // 팔로우 처리는 아직 안 함
        AppButton(
            modifier = Modifier.width(85.dp),
            text = "Follow",
            onClick = {},
            size = ButtonSize.Small,
        )
    }
}

// 13000 → "13k", 1500 → "1.5k", 860 → "860"
private fun formatReviewCount(count: Int): String {
    if (count < 1000) return count.toString()
    val thousands = count / 1000
    val hundreds = count % 1000 / 100
    return if (hundreds == 0) "${thousands}k" else "$thousands.${hundreds}k"
}

// 인분 + 개수 (Ingredient / Procedure 탭 공통)
@Composable
private fun ServeCountRow(serve: Int, countText: String) {
    Row(
        modifier = Modifier.padding(vertical = 3.5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            modifier = Modifier.size(17.dp),
            imageVector = Icons.Outlined.RoomService,
            contentDescription = "인분",
            tint = AppColors.gray3,
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = "$serve serve",
            color = AppColors.gray3,
            style = AppTextStyles.smallerTextRegular,
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = countText,
            color = AppColors.gray3,
            style = AppTextStyles.smallerTextRegular,
        )
    }
}

@Composable
private fun IngredientList(serve: Int, ingredients: List<RecipeIngredient>) {
    Column {
        ServeCountRow(serve = serve, countText = "${ingredients.size} Items")
        Spacer(modifier = Modifier.height(20.dp))

        // 재료 목록 (여기만 스크롤)
        LazyColumn(
            contentPadding = PaddingValues(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(
                items = ingredients,
                key = { it.ingredient.id },
            ) { recipeIngredient ->
                IngredientItem(
                    recipeIngredient = recipeIngredient,
                    onClick = {},
                )
            }
        }
    }
}

@Composable
private fun ProcedureList(serve: Int, procedures: List<Procedure>) {
    Column {
        ServeCountRow(serve = serve, countText = "${procedures.size} Steps")
        Spacer(modifier = Modifier.height(20.dp))

        if (procedures.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "등록된 조리 순서가 없어요",
                    color = AppColors.gray3,
                    style = AppTextStyles.normalTextRegular,
                )
            }
            return@Column
        }

        // 조리 순서 목록 (여기만 스크롤)
        LazyColumn(
            contentPadding = PaddingValues(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(
                items = procedures,
                key = { it.step },
            ) { procedure ->
                ProcedureItem(procedure = procedure)
            }
        }
    }
}

@Preview(showBackground = true, name = "Loading")
@Composable
private fun RecipeDetailScreenLoadingPreview() {
    RecipeDetailScreen(
        state = RecipeDetailState.Loading,
        onBackClick = {},
        selectedTab = RecipeDetailTab.Ingredient,
        onTabChange = {},
        reviewCountText = "",
    )
}

@Preview(showBackground = true, name = "Error")
@Composable
private fun RecipeDetailScreenErrorPreview() {
    RecipeDetailScreen(
        state = RecipeDetailState.Error("서버 문제"),
        onBackClick = {},
        selectedTab = RecipeDetailTab.Ingredient,
        onTabChange = {},
        reviewCountText = "",
    )
}

// 프리뷰용 샘플 데이터
private fun previewRecipeDetails(): RecipeDetails {
    val names = listOf("Tomatos", "Cabbage", "Taco", "Slice Bread", "Green onion")
    val recipe = Recipe(
        id = 1,
        category = "Indian",
        name = "Spicy chicken burger with French fries",
        image = "https://cdn.pixabay.com/photo/2017/11/10/15/04/steak-2936531_1280.jpg",
        chef = "Laura wilson",
        time = "20 min",
        rating = 4.0,
        reviewCount = 13000,
        serve = 1,
        chefImage = "",
        chefLocation = "Lagos, Nigeria",
        ingredients = names.mapIndexed { index, name ->
            RecipeIngredient(
                ingredient = Ingredient(id = index.toLong() + 1, name = name, image = ""),
                amount = if (index == 0) 500 else 300,
            )
        },
    )

    val procedures = listOf(
        "Lorem Ipsum tempor incididunt ut labore et dolore, in voluptate velit esse cillum dolore eu fugiat nulla pariatur?",
        "Tempor incididunt ut labore et dolore, in voluptate velit esse cillum dolore eu fugiat nulla pariatur?",
        "Lorem Ipsum tempor incididunt ut labore et dolore, in voluptate velit esse.",
    ).mapIndexed { index, content ->
        Procedure(recipeId = recipe.id, step = index + 1, content = content)
    }

    return RecipeDetails(
        recipe = recipe,
        ingredients = recipe.ingredients,
        procedures = procedures,
    )
}

@Preview(showBackground = true, name = "Success - Ingredient")
@Composable
private fun RecipeDetailScreenSuccessPreview() {
    var selectedTab by remember { mutableStateOf(RecipeDetailTab.Ingredient) }

    RecipeDetailScreen(
        state = RecipeDetailState.Success(previewRecipeDetails()),
        onBackClick = {},
        selectedTab = selectedTab,
        onTabChange = { selectedTab = it },
        reviewCountText = "13k",
    )
}

@Preview(showBackground = true, name = "Success - Procedure")
@Composable
private fun RecipeDetailScreenProcedurePreview() {
    RecipeDetailScreen(
        state = RecipeDetailState.Success(previewRecipeDetails()),
        onBackClick = {},
        selectedTab = RecipeDetailTab.Procedure,
        onTabChange = {},
        reviewCountText = "13k",
    )
}

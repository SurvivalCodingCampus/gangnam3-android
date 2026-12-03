package com.suwonsmartapp.recipeapp.presentation.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.rememberAsyncImagePainter
import com.suwonsmartapp.recipeapp.R
import com.suwonsmartapp.recipeapp.domain.model.Recipe
import com.suwonsmartapp.recipeapp.domain.model.RecipeCategory as DataRecipeCategory
import com.suwonsmartapp.recipeapp.domain.model.UserSummary
import com.suwonsmartapp.recipeapp.ui.AppColors
import com.suwonsmartapp.recipeapp.ui.AppTextStyles
import kotlin.math.roundToInt

// New Recipes 영역의 가로 카드
// 음식 사진이 카드 오른쪽 위로 튀어나와 있다
@Composable
fun NewRecipeCard(
    recipe: Recipe,
    modifier: Modifier = Modifier,
) {
    Box(
        // 폭은 부모가 정한다 (디자인 기준 251)
        modifier = modifier.height(height = 125.dp),
    ) {
        Box(
            modifier = Modifier
                .align(alignment = Alignment.BottomCenter)
                .fillMaxWidth()
                .height(height = 95.dp)
                // 디자인의 그림자는 아주 옅다
                .shadow(
                    elevation = 6.dp,
                    shape = RoundedCornerShape(size = 10.dp),
                    ambientColor = SHADOW_COLOR,
                    spotColor = SHADOW_COLOR,
                )
                .background(color = AppColors.white)
                .padding(all = 10.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    // 사진과 겹치지 않게 오른쪽을 비워 둔다
                    .padding(end = 90.dp),
            ) {
                Text(
                    text = recipe.title,
                    style = AppTextStyles.smallTextBold,
                    color = AppColors.gray1,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(height = 10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(space = 3.dp)) {
                    repeat(times = recipe.rating.roundToInt().coerceIn(0, MAX_STARS)) {
                        Icon(
                            modifier = Modifier.size(size = 10.dp),
                            painter = painterResource(id = R.drawable.star),
                            contentDescription = null,
                            tint = AppColors.rating,
                        )
                    }
                }
            }
            Row(
                modifier = Modifier
                    .align(alignment = Alignment.BottomStart)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    modifier = Modifier
                        .size(size = 25.dp)
                        .clip(shape = CircleShape),
                    painter = rememberAsyncImagePainter(
                        model = recipe.chef.profileImageUrl,
                        placeholder = painterResource(id = R.drawable.icon_profile),
                        error = painterResource(id = R.drawable.icon_profile),
                    ),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                )
                Spacer(modifier = Modifier.width(width = 8.dp))
                Text(
                    modifier = Modifier.weight(weight = 1f),
                    text = stringResource(id = R.string.recipe_chef, recipe.chef.name),
                    style = AppTextStyles.smallerTextRegular,
                    color = AppColors.gray3,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.width(width = 8.dp))
                Icon(
                    modifier = Modifier.size(size = 17.dp),
                    painter = painterResource(id = R.drawable.timer),
                    contentDescription = null,
                    tint = AppColors.gray3,
                )
                Spacer(modifier = Modifier.width(width = 5.dp))
                Text(
                    text = stringResource(
                        id = R.string.home_new_recipe_minutes,
                        recipe.cookingTimeMinutes,
                    ),
                    style = AppTextStyles.smallerTextRegular,
                    color = AppColors.gray3,
                )
            }
        }
        Image(
            modifier = Modifier
                .align(alignment = Alignment.TopEnd)
                .padding(end = 10.dp)
                .size(size = 80.dp)
                .shadow(
                    elevation = 6.dp,
                    shape = CircleShape,
                    ambientColor = SHADOW_COLOR,
                    spotColor = SHADOW_COLOR,
                )
                .clip(shape = CircleShape),
            painter = rememberAsyncImagePainter(
                model = recipe.imageUrl,
                placeholder = painterResource(id = R.drawable.traditional_spare_ribs_baked),
                error = painterResource(id = R.drawable.traditional_spare_ribs_baked),
            ),
            contentDescription = recipe.title,
            contentScale = ContentScale.Crop,
        )
    }
}

private const val MAX_STARS = 5
private val SHADOW_COLOR = AppColors.black1.copy(alpha = 0.3f)

@Preview(showBackground = true)
@Composable
private fun NewRecipeCardPreview() {
    NewRecipeCard(
        modifier = Modifier
            .padding(all = 10.dp)
            .width(width = 251.dp),
        recipe = Recipe(
            id = "1",
            category = DataRecipeCategory.INDIAN,
            title = "Steak with tomato sauce and bulgur rice",
            imageUrl = "",
            videoUrl = "",
            chef = UserSummary(id = "chef", name = "James Milner", profileImageUrl = "", location = ""),
            cookingTimeMinutes = 20,
            reviewCount = 0,
            createAt = 0L,
            rating = 5.0,
        ),
    )
}

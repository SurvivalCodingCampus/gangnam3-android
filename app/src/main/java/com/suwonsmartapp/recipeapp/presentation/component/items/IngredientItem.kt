package com.suwonsmartapp.recipeapp.presentation.component.items

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.rememberAsyncImagePainter
import com.suwonsmartapp.recipeapp.R
import com.suwonsmartapp.recipeapp.domain.model.Ingredient
import com.suwonsmartapp.recipeapp.ui.AppColors
import com.suwonsmartapp.recipeapp.ui.AppTextStyles

@Composable
fun IngredientItem(
    ingredient: Ingredient,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            // 디자인 : gray4 의 50% 투명도
            .background(AppColors.gray4.copy(alpha = 0.5f))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
// 재료 이미지 (52dp 흰 배경 + 안쪽 6dp 여백 = 이미지 40dp)
        Image(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(AppColors.white)
                .padding(6.dp),
            painter = if (ingredient.imageUrl.isBlank()) {
                painterResource(id = R.drawable.iu)
            } else {
                rememberAsyncImagePainter(ingredient.imageUrl)
            },
            contentScale = ContentScale.Fit,
            contentDescription = ingredient.description,
        )
        Spacer(modifier = Modifier.width(16.dp))

// 재료 명
        Text(
            modifier = Modifier
                .weight(1f)
                .padding(
                    top = 29.dp,
                    bottom = 23.dp,
                ),
            text = ingredient.name,
            color = AppColors.black2,
            style = AppTextStyles.normalTextBold,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )

// 그램
        Text(
            modifier = Modifier
                .align(Alignment.Bottom)
                .padding(bottom = 27.dp),
            text = "${ingredient.grams}g",
            color = AppColors.gray3,
            style = AppTextStyles.smallTextRegular,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun IngredientItemPreview() {
    val testIngredient = Ingredient(
        name = "TomatosTomatosTomatosTomatosTomatosTomatosTomatosTomatosTomatosTomatosTomatosTomatos",
        imageUrl = "",
        grams = 500,
        description = "토마토 사진입니다",
    )
    IngredientItem(testIngredient)
}

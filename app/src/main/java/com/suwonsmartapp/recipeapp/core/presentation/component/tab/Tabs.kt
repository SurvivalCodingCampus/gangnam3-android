package com.suwonsmartapp.recipeapp.core.presentation.component.tab

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.suwonsmartapp.recipeapp.core.presentation.theme.AppColors
import com.suwonsmartapp.recipeapp.core.presentation.theme.AppTextStyles

@Composable
fun <T> Tabs(
    items: List<T>,
    selectedItem: T?, // null이면 선택 없음
    onValueChange: (T) -> Unit,
    itemLabel: (T) -> String, // 탭에 보일 글자
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.HorizontalOrVertical = Arrangement.spacedBy(space = 10.dp),
    showBorder: Boolean = true, // false면 테두리 없음
    contentPadding: PaddingValues = PaddingValues(horizontal = 10.dp, vertical = 5.dp), // 탭 안쪽 여백
    // slot: 탭 안에 들어갈 내용 (기본은 글자만)
    tabContent: @Composable (item: T, contentColor: Color) -> Unit = { item, contentColor ->
        Text(
            text = itemLabel(item),
            style = AppTextStyles.smallerTextRegular,
            color = contentColor,
        )
    },
) {
    // 글자 크기만큼만 차지하고, 넘치면 다음 줄로
    FlowRow(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement,
        verticalArrangement = Arrangement.spacedBy(space = 10.dp),
    ) {
        items.forEach { item ->
            val isTapped = item == selectedItem

            val (backgroundColor, contentColor, borderColor) = if (isTapped) {
                Triple(AppColors.primary100, AppColors.white, AppColors.primary100)
            } else {
                Triple(AppColors.white, AppColors.primary80, AppColors.primary80)
            }

            val borderRadius = 10.dp
            // 0.dp는 "가장 얇은 선(Hairline)"이라 그려짐 → 아예 border를 안 붙여야 함
            val borderModifier = if (showBorder) {
                Modifier.border(
                    width = 1.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(borderRadius),
                )
            } else {
                Modifier
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(borderRadius))
                    .background(color = backgroundColor)
                    .then(borderModifier)
                    .clickable { onValueChange(item) }
                    .padding(contentPadding),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabContent(item, contentColor)
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
private fun TabsPreview() {
    var selected by remember { mutableStateOf("All") }

    Tabs(
        items = listOf("All", "Newest", "Oldest", "Popularity"),
        selectedItem = selected,
        onValueChange = { selected = it },
        itemLabel = { it },
    )
}

@Preview(showBackground = true)
@Composable
private fun RatingTabsPreview() {
    var selected by remember { mutableIntStateOf(4) }

    Tabs(
        items = listOf(5, 4, 3, 2, 1),
        selectedItem = selected,
        onValueChange = { selected = it },
        itemLabel = { it.toString() },
        tabContent = { rate, contentColor ->
            Text(
                text = rate.toString(),
                style = AppTextStyles.smallerTextRegular,
                color = contentColor,
            )
            Spacer(modifier = Modifier.width(5.dp))
            Icon(
                modifier = Modifier.size(18.dp),
                imageVector = Icons.Filled.Star,
                contentDescription = "별점 ${rate}점",
                tint = contentColor,
            )
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun StarTabPreview() {
    Tabs(
        items = listOf("Dinner"),
        selectedItem = null,
        onValueChange = {},
        itemLabel = { it },
        tabContent = { label, contentColor ->
            Text(
                text = label,
                style = AppTextStyles.smallerTextRegular,
                color = contentColor,
            )
            Spacer(modifier = Modifier.width(5.dp))
            Icon(
                modifier = Modifier.size(18.dp),
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = contentColor,
            )
        },
    )
}

package com.suwonsmartapp.recipeapp.recipe.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.suwonsmartapp.recipeapp.core.presentation.theme.AppColors
import com.suwonsmartapp.recipeapp.core.presentation.theme.AppTextStyles
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Procedure

// 조리 순서 카드 (Step N + 설명)
@Composable
fun ProcedureItem(
    procedure: Procedure,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = AppColors.gray4.copy(alpha = 0.5f),
                shape = RoundedCornerShape(12.dp),
            )
            .padding(horizontal = 15.dp, vertical = 10.dp),
    ) {
        Text(
            text = "Step ${procedure.step}",
            color = AppColors.label,
            style = AppTextStyles.smallerTextBold,
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = procedure.content,
            color = AppColors.gray3,
            style = AppTextStyles.smallerTextRegular,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProcedureItemPreview() {
    ProcedureItem(
        procedure = Procedure(
            recipeId = 1,
            step = 1,
            content = "Lorem Ipsum tempor incididunt ut labore et dolore, in voluptate velit esse cillum dolore eu fugiat nulla pariatur?",
        ),
    )
}

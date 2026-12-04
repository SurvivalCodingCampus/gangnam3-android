package com.suwonsmartapp.recipeapp.core.presentation.component.snackbar

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.suwonsmartapp.recipeapp.core.presentation.theme.AppColors
import com.suwonsmartapp.recipeapp.core.presentation.theme.AppTextStyles

// 어느 화면이든 Scaffold의 snackbarHost에 넣어서 재사용
// 메시지 띄우기: hostState.showSnackbar("메시지")
@Composable
fun AppSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    SnackbarHost(
        hostState = hostState,
        modifier = modifier,
    ) { data ->
        AppSnackbar(message = data.visuals.message)
    }
}

// 모양만 그리는 스낵바 (상태 없음 -> 프리뷰 가능)
@Composable
fun AppSnackbar(
    message: String,
    modifier: Modifier = Modifier,
) {
    Snackbar(
        modifier = modifier.padding(12.dp),
        shape = RoundedCornerShape(10.dp),
        containerColor = AppColors.black2,
        contentColor = AppColors.white,
    ) {
        Text(
            text = message,
            style = AppTextStyles.smallTextRegular,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AppSnackbarPreview() {
    AppSnackbar(message = "필터가 적용되었습니다")
}

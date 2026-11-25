package com.example.gangnam3.presentation.component

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp

/** 불러오기 실패 문구와 다시 시도 버튼. 구독이 끊긴 화면을 되살릴 수 있게 한다. */
@Composable
fun LoadErrorMessage(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = message, fontSize = 14.sp, color = Color(0xFFB3261E))
        TextButton(onClick = onRetry) { Text("다시 시도", color = Color(0xFF0E6E57)) }
    }
}

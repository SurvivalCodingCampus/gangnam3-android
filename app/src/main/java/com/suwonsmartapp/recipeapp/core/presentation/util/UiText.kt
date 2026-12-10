package com.suwonsmartapp.recipeapp.core.presentation.util

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

// 화면에 보여줄 문자열 (ViewModel은 Context 없이 리소스 id만 들고 있고, 화면에서 실제 문자열로 바꿈)
sealed interface UiText {
    data class DynamicString(val value: String) : UiText

    // args를 List로 둬서 equals 비교가 됨 (테스트에서 isEqualTo로 검증 가능)
    data class StringResource(
        @param:StringRes val id: Int,
        val args: List<Any> = emptyList(),
    ) : UiText

    @Composable
    fun asString(): String = when (this) {
        is DynamicString -> value
        is StringResource -> stringResource(id, *args.toTypedArray())
    }

    fun asString(context: Context): String = when (this) {
        is DynamicString -> value
        is StringResource -> context.getString(id, *args.toTypedArray())
    }
}

package com.suwonsmartapp.recipeapp.core.routing

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// 여러 기능을 묶는 화면 (하단 탭 컨테이너)
@Serializable
data object MainKey : NavKey

// 아직 기능이 없는 탭
@Serializable
data object NotificationsKey : NavKey

@Serializable
data object ProfileKey : NavKey

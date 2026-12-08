package com.suwonsmartapp.recipeapp.auth.presentation.splash

data class SplashState(
    // 연결 여부를 확인하기 전에는 false -> 확인 전에 버튼이 눌리지 않게
    val isNetworkConnected: Boolean = false,
)

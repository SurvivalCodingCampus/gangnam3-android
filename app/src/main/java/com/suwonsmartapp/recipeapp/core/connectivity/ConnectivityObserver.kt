package com.suwonsmartapp.recipeapp.core.connectivity

import kotlinx.coroutines.flow.Flow

// 네트워크 연결 상태를 알려주는 역할 (구현체는 flavor별 DI 모듈에서 결정)
interface ConnectivityObserver {
    // 연결되면 true, 끊기면 false (구독하자마자 현재 상태부터 받음)
    val isConnectedFlow: Flow<Boolean>
}

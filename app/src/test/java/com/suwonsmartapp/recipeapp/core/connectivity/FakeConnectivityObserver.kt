package com.suwonsmartapp.recipeapp.core.connectivity

import kotlinx.coroutines.flow.MutableStateFlow

// 테스트에서 연결 상태를 마음대로 바꾸기 위한 가짜 구현체
class FakeConnectivityObserver(
    initialConnected: Boolean,
) : ConnectivityObserver {
    override val isConnected = MutableStateFlow(initialConnected)

    fun setConnected(connected: Boolean) {
        isConnected.value = connected
    }
}

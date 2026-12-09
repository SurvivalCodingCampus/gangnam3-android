package com.suwonsmartapp.recipeapp.auth.presentation.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suwonsmartapp.recipeapp.core.connectivity.ConnectivityObserver
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SplashViewModel(
    private val connectivityObserver: ConnectivityObserver,
) : ViewModel() {
    // 버튼 활성화처럼 "계속 보여야 하는 것"은 State
    private val _state = MutableStateFlow(SplashState())
    val state: StateFlow<SplashState> = _state.asStateFlow()

    // 스낵바처럼 "한 번만 일어나는 것"은 Event
    // replay 0 -> 회전해서 다시 구독해도 지난 이벤트는 안 옴
    // 단, 구독자가 없을 때 보낸 값은 버려짐 (화면이 구독하기 전 진입 직후 이벤트는 사라질 수 있음)
    private val _events = MutableSharedFlow<SplashEvent>()
    val events = _events.asSharedFlow()

    init {
        observeNetwork()
    }

    // ViewModel은 화면 회전에도 살아있어서 감지도 한 번만 시작됨
    private fun observeNetwork() {
        viewModelScope.launch {
            // 직전 연결 상태 (null이면 아직 한 번도 못 받음 = 화면 진입 직후)
            var wasConnected: Boolean? = null

            connectivityObserver.isConnectedFlow.collect { isConnected ->
                _state.update { it.copy(isNetworkConnected = isConnected) }

                when {
                    // 진입 시 끊겨 있거나, 보다가 끊김
                    !isConnected -> _events.emit(SplashEvent.ShowNetworkDisconnectedMessage)
                    // 끊겨 있다가 다시 연결됨 (처음부터 연결돼 있으면 알림 없음)
                    wasConnected == false -> _events.emit(SplashEvent.ShowNetworkConnectedMessage)
                }
                wasConnected = isConnected
            }
        }
    }

    // 화면의 모든 이벤트는 여기 한 곳으로 들어옴
    fun onAction(action: SplashAction) {
        when (action) {
            // 화면 이동도 이벤트로 보냄 -> 회전해도 다시 이동하지 않음
            SplashAction.OnStartClick -> {
                viewModelScope.launch {
                    _events.emit(SplashEvent.NavigateToSignIn)
                }
            }
        }
    }
}

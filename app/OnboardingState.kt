package com.example.gangnam3.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gangnam3.core.network.NetworkMonitor
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OnboardingState(
    val isNetworkConnected: Boolean = true
)

sealed interface OnboardingEvent {
    data class ShowSnackbar(val message: String) : OnboardingEvent
    data object NavigateToHome : OnboardingEvent
}

class OnboardingViewModel(
    private val networkMonitor: NetworkMonitor
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingState())
    val state: StateFlow<OnboardingState> = _state.asStateFlow()

    private val _event = MutableSharedFlow<OnboardingEvent>()
    val event: SharedFlow<OnboardingEvent> = _event.asSharedFlow()

    private var isFirstEmission = true
    private var previousConnected: Boolean? = null

    init {
        observeNetwork()
    }

    private fun observeNetwork() {
        viewModelScope.launch {
            networkMonitor.isOnline.collect { connected ->
                _state.update { it.copy(isNetworkConnected = connected) }

                if (isFirstEmission) {
                    isFirstEmission = false
                    previousConnected = connected
                    if (!connected) {
                        _event.emit(
                            OnboardingEvent.ShowSnackbar("비행기 모드 또는 네트워크 비연결 상태입니다.")
                        )
                    }
                } else if (previousConnected != connected) {
                    previousConnected = connected
                    if (connected) {
                        _event.emit(OnboardingEvent.ShowSnackbar("네트워크가 다시 연결되었습니다."))
                    } else {
                        _event.emit(
                            OnboardingEvent.ShowSnackbar("네트워크 연결이 끊어졌습니다. 연결을 확인해 주세요.")
                        )
                    }
                }
            }
        }
    }

    fun onStartCookingClick() {
        viewModelScope.launch {
            if (_state.value.isNetworkConnected) {
                _event.emit(OnboardingEvent.NavigateToHome)
            } else {
                _event.emit(OnboardingEvent.ShowSnackbar("네트워크 연결 후 Start Cooking을 진행해 주세요."))
            }
        }
    }
}
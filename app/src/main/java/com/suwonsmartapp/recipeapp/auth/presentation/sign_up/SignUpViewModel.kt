package com.suwonsmartapp.recipeapp.auth.presentation.sign_up

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// 회원가입 폼 (아직 서버 연동 없음 -> 버튼 누르면 바로 메인으로)
class SignUpViewModel(
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    // 프로세스가 죽었다 살아나도 다시 입력하기 귀찮은 값만 복원 (비밀번호는 보안상 저장 안 함)
    private val _state = MutableStateFlow(
        SignUpState(
            name = savedStateHandle[KEY_NAME] ?: "",
            email = savedStateHandle[KEY_EMAIL] ?: "",
            isTermsAccepted = savedStateHandle[KEY_TERMS] ?: false,
        ),
    )
    val state: StateFlow<SignUpState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<SignUpEvent>()
    val events = _events.asSharedFlow()

    fun onAction(action: SignUpAction) {
        when (action) {
            is SignUpAction.OnNameChange -> {
                savedStateHandle[KEY_NAME] = action.name
                _state.update { it.copy(name = action.name) }
            }

            is SignUpAction.OnEmailChange -> {
                savedStateHandle[KEY_EMAIL] = action.email
                _state.update { it.copy(email = action.email) }
            }

            is SignUpAction.OnPasswordChange -> _state.update { it.copy(password = action.password) }
            is SignUpAction.OnConfirmPasswordChange -> _state.update { it.copy(confirmPassword = action.confirmPassword) }

            SignUpAction.OnTermsClick -> {
                val isAccepted = !_state.value.isTermsAccepted
                savedStateHandle[KEY_TERMS] = isAccepted
                _state.update { it.copy(isTermsAccepted = isAccepted) }
            }

            SignUpAction.OnSignUpClick -> viewModelScope.launch { _events.emit(SignUpEvent.NavigateToMain) }
            SignUpAction.OnSignInClick -> viewModelScope.launch { _events.emit(SignUpEvent.NavigateToSignIn) }
            SignUpAction.OnGoogleClick,
            SignUpAction.OnFacebookClick -> Unit
        }
    }

    private companion object {
        const val KEY_NAME = "name"
        const val KEY_EMAIL = "email"
        const val KEY_TERMS = "isTermsAccepted"
    }
}

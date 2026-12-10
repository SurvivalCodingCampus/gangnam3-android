package com.suwonsmartapp.recipeapp.auth.presentation.sign_in

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suwonsmartapp.recipeapp.R
import com.suwonsmartapp.recipeapp.auth.domain.repositories.AuthRepository
import com.suwonsmartapp.recipeapp.core.domain.DataError
import com.suwonsmartapp.recipeapp.core.domain.onFailure
import com.suwonsmartapp.recipeapp.core.domain.onSuccess
import com.suwonsmartapp.recipeapp.core.presentation.util.UiText
import com.suwonsmartapp.recipeapp.core.presentation.util.toUiText
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SignInViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(SignInState())
    val state: StateFlow<SignInState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<SignInEvent>()
    val events = _events.asSharedFlow()

    fun onAction(action: SignInAction) {
        when (action) {
            // 다시 입력하면 에러 문구 지움
            is SignInAction.OnEmailChange -> _state.update { it.copy(email = action.email, error = null) }
            is SignInAction.OnPasswordChange -> _state.update { it.copy(password = action.password, error = null) }
            SignInAction.OnSignInClick -> signIn()
            SignInAction.OnSignUpClick -> viewModelScope.launch { _events.emit(SignInEvent.NavigateToSignUp) }
            SignInAction.OnForgotPasswordClick,
            SignInAction.OnGoogleClick,
            SignInAction.OnFacebookClick -> Unit
        }
    }

    private fun signIn() {
        viewModelScope.launch {
            authRepository.signIn(
                email = _state.value.email,
                password = _state.value.password,
            )
                .onSuccess { _events.emit(SignInEvent.NavigateToMain) }
                .onFailure { error ->
                    // 401 -> 계정 틀림, 나머지는 공용 문구
                    val message = if (error == DataError.Network.UNAUTHORIZED) {
                        UiText.StringResource(R.string.sign_in_invalid_credentials)
                    } else {
                        error.toUiText()
                    }
                    _state.update { it.copy(error = message) }
                }
        }
    }
}

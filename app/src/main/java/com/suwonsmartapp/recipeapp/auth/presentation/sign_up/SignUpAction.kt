package com.suwonsmartapp.recipeapp.auth.presentation.sign_up

sealed interface SignUpAction {
    data class OnNameChange(val name: String) : SignUpAction
    data class OnEmailChange(val email: String) : SignUpAction
    data class OnPasswordChange(val password: String) : SignUpAction
    data class OnConfirmPasswordChange(val confirmPassword: String) : SignUpAction
    data object OnTermsClick : SignUpAction
    data object OnSignUpClick : SignUpAction
    data object OnSignInClick : SignUpAction

    // 아직 기능 없음 (버튼만 있음)
    data object OnGoogleClick : SignUpAction
    data object OnFacebookClick : SignUpAction
}

package com.suwonsmartapp.recipeapp.auth.presentation.sign_in

sealed interface SignInAction {
    data class OnEmailChange(val email: String) : SignInAction
    data class OnPasswordChange(val password: String) : SignInAction
    data object OnSignInClick : SignInAction
    data object OnSignUpClick : SignInAction

    // 아직 기능 없음 (버튼만 있음)
    data object OnForgotPasswordClick : SignInAction
    data object OnGoogleClick : SignInAction
    data object OnFacebookClick : SignInAction
}

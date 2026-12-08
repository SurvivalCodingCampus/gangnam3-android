package com.example.gangnam3.presentation.onboarding

sealed interface OnboardingEvent {
    data class ShowSnackbar(val message: String) : OnboardingEvent
    data object NavigateToHome : OnboardingEvent
}

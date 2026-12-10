package com.suwonsmartapp.recipeapp.auth.presentation.sign_up

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel

@Composable
fun SignUpRoot(
    onNavigateToMain: () -> Unit,
    onNavigateToSignIn: () -> Unit,
    viewModel: SignUpViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel.events) {
        viewModel.events.collect { event ->
            when (event) {
                SignUpEvent.NavigateToMain -> onNavigateToMain()
                SignUpEvent.NavigateToSignIn -> onNavigateToSignIn()
            }
        }
    }

    SignUpScreen(
        state = state,
        onAction = viewModel::onAction,
    )
}

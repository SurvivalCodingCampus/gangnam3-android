package com.suwonsmartapp.recipeapp.auth.presentation.sign_in

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel

@Composable
fun SignInRoot(
    onNavigateToMain: () -> Unit,
    onNavigateToSignUp: () -> Unit,
    viewModel: SignInViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel.events) {
        viewModel.events.collect { event ->
            when (event) {
                SignInEvent.NavigateToMain -> onNavigateToMain()
                SignInEvent.NavigateToSignUp -> onNavigateToSignUp()
            }
        }
    }

    SignInScreen(
        state = state,
        onAction = viewModel::onAction,
    )
}

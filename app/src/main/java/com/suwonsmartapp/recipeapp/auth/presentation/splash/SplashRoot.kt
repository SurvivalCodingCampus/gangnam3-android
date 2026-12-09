package com.suwonsmartapp.recipeapp.auth.presentation.splash

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.suwonsmartapp.recipeapp.R
import org.koin.androidx.compose.koinViewModel

// ViewModel 주입 + 일회성 이벤트(스낵바, 화면 이동) 처리
@Composable
fun SplashRoot(
    onNavigateToSignIn: () -> Unit,
    viewModel: SplashViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // LaunchedEffect 안에서는 stringResource를 못 쓰니 미리 꺼내둠
    val disconnectedMessage = stringResource(R.string.network_disconnected_message)
    val connectedMessage = stringResource(R.string.network_connected_message)

    LaunchedEffect(viewModel.events) {
        viewModel.events.collect { event ->
            when (event) {
                SplashEvent.ShowNetworkDisconnectedMessage -> snackbarHostState.showSnackbar(disconnectedMessage)
                SplashEvent.ShowNetworkConnectedMessage -> snackbarHostState.showSnackbar(connectedMessage)
                SplashEvent.NavigateToSignIn -> onNavigateToSignIn()
            }
        }
    }

    SplashScreen(
        state = state,
        onAction = viewModel::onAction,
        snackbarHostState = snackbarHostState,
    )
}

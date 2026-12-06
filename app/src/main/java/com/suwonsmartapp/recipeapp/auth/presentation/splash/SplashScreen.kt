package com.suwonsmartapp.recipeapp.auth.presentation.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.suwonsmartapp.recipeapp.R
import com.suwonsmartapp.recipeapp.core.presentation.component.snackbar.AppSnackbarHost
import com.suwonsmartapp.recipeapp.core.presentation.theme.AppColors
import com.suwonsmartapp.recipeapp.core.presentation.theme.AppTextStyles
import org.koin.androidx.compose.koinViewModel

// ViewModel과 연결하는 Root (상태를 가진 쪽)
@Composable
fun SplashScreenRoot(
    onStartClick: () -> Unit,
    viewModel: SplashScreenViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // LaunchedEffect 안에서는 stringResource를 못 쓰니 미리 꺼내둠
    val disconnectedMessage = stringResource(R.string.network_disconnected_message)
    val connectedMessage = stringResource(R.string.network_connected_message)

    // 일회성 이벤트 수집 -> 스낵바는 화면(Root)에서만 띄움
    LaunchedEffect(viewModel.event) {
        viewModel.event.collect { event ->
            when (event) {
                SplashEvent.ShowNetworkDisconnectedMessage -> snackbarHostState.showSnackbar(disconnectedMessage)
                SplashEvent.ShowNetworkConnectedMessage -> snackbarHostState.showSnackbar(connectedMessage)
            }
        }
    }

    val onAction: (SplashAction) -> Unit = { action ->
        when (action) {
            // 네비게이션은 Root가 처리
            SplashAction.StartClick -> onStartClick()
        }
    }

    SplashScreen(
        state = state,
        onAction = onAction,
        snackbarHostState = snackbarHostState,
    )
}

// 화면만 그리는 Screen (상태 없음)
@Composable
fun SplashScreen(
    state: SplashState,
    onAction: (SplashAction) -> Unit,
    modifier: Modifier = Modifier,
    // 밖에서 넘겨받음 -> Root는 이벤트로, 테스트/프리뷰는 직접 showSnackbar 호출 가능
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Image(
            modifier = Modifier.fillMaxSize(),
            painter = painterResource(id = R.drawable.background),
            contentDescription = stringResource(id = R.string.splash_background),
            contentScale = ContentScale.Crop,
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = 60.dp,
                    end = 50.dp,
                    bottom = 50.dp,
                    start = 50.dp,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                modifier = Modifier.size(size = 79.dp),
                painter = painterResource(id = R.drawable.chef_hat),
                contentDescription = stringResource(id = R.string.splash_chef_hat),
            )
            Spacer(modifier = Modifier.height(height = 14.dp))
            Text(
                text = stringResource(id = R.string.splash_header),
                style = AppTextStyles.mediumTextBold,
                color = AppColors.white,
            )
            Spacer(modifier = Modifier.weight(weight = 1f))
            Text(
                text = stringResource(id = R.string.splash_content),
                style = AppTextStyles.titleTextBold,
                color = AppColors.white,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(height = 20.dp))
            Text(
                text = stringResource(id = R.string.splash_content_description),
                style = AppTextStyles.normalTextRegular,
                color = AppColors.white,
            )
            Spacer(modifier = Modifier.height(height = 64.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        // 비활성화면 회색
                        color = if (state.isNetworkConnected) AppColors.primary100 else AppColors.gray3,
                        shape = RoundedCornerShape(size = 10.dp),
                    )
                    .clickable(enabled = state.isNetworkConnected) { onAction(SplashAction.StartClick) }
                    .padding(vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = stringResource(id = R.string.splash_start_cooking),
                    style = AppTextStyles.normalTextBold,
                    color = AppColors.white,
                )
                Spacer(modifier = Modifier.width(width = 9.dp))
                Icon(
                    modifier = Modifier.size(size = 20.dp),
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = stringResource(id = R.string.splash_arrow_forward),
                    tint = AppColors.white,
                )
            }
        }

        // 배경 이미지를 꽉 채우려고 Scaffold 대신 Box 아래쪽에 직접 배치
        AppSnackbarHost(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding(),
            hostState = snackbarHostState,
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    SplashScreen(state = SplashState(isNetworkConnected = true), onAction = {})
}

@Preview(showBackground = true, name = "Disconnected")
@Composable
private fun SplashScreenDisconnectedPreview() {
    SplashScreen(state = SplashState(isNetworkConnected = false), onAction = {})
}

// 스낵바가 뜬 화면 (Interactive 모드나 기기에서 실행하면 보임)
@Preview(showBackground = true, name = "Snackbar")
@Composable
private fun SplashScreenSnackbarPreview() {
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        snackbarHostState.showSnackbar("네트워크에 연결되어 있지 않습니다")
    }

    SplashScreen(
        state = SplashState(isNetworkConnected = false),
        onAction = {},
        snackbarHostState = snackbarHostState,
    )
}

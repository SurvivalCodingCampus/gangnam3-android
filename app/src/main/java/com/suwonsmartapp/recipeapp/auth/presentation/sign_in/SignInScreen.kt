package com.suwonsmartapp.recipeapp.auth.presentation.sign_in

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.suwonsmartapp.recipeapp.R
import com.suwonsmartapp.recipeapp.auth.presentation.component.SocialSignInSection
import com.suwonsmartapp.recipeapp.core.presentation.component.button.AppButton
import com.suwonsmartapp.recipeapp.core.presentation.component.input.InputField
import com.suwonsmartapp.recipeapp.core.presentation.theme.AppColors
import com.suwonsmartapp.recipeapp.core.presentation.theme.AppTextStyles
import com.suwonsmartapp.recipeapp.core.presentation.util.UiText

// state + onAction만 받는 Screen (Preview 가능)
@Composable
fun SignInScreen(
    state: SignInState,
    onAction: (SignInAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppColors.white)
            .safeDrawingPadding()
            .padding(
                horizontal = 30.dp,
            )
    ) {
        // 웰컴
        Column(
            modifier = Modifier.padding(
                top = 50.dp,
                bottom = 57.dp,
            )
        ) {
            Text(
                text = "Hello,",
                color = AppColors.black1,
                style = AppTextStyles.headerTextBold,
            )
            Text(
                text = "Welcome Back!",
                color = AppColors.label,
                style = AppTextStyles.largeTextRegular,
            )
        }

        // 입력란
        Column(
            verticalArrangement = Arrangement.spacedBy(30.dp)
        ) {
            InputField(
                label = "Email",
                placeholder = "Enter Email",
                value = state.email,
                onValueChange = { onAction(SignInAction.OnEmailChange(it)) },
            )
            InputField(
                label = "Password",
                placeholder = "Enter Password",
                value = state.password,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                onValueChange = { onAction(SignInAction.OnPasswordChange(it)) },
            )
        }

        // 로그인 실패 문구
        if (state.error != null) {
            Text(
                modifier = Modifier.padding(
                    top = 10.dp,
                    start = 10.dp,
                ),
                text = state.error.asString(),
                color = AppColors.warning,
                style = AppTextStyles.smallerTextRegular,
            )
        }

        // 비밀번호 찾기
        Text(
            modifier = Modifier
                .padding(
                    top = 20.dp,
                    start = 10.dp,
                    bottom = 25.dp,
                )
                .clickable { onAction(SignInAction.OnForgotPasswordClick) },
            text = "Forgot Password?",
            color = AppColors.secondary100,
            style = AppTextStyles.smallerTextRegular,
        )

        // 로그인 버튼
        AppButton(
            text = "Sign In",
            onClick = { onAction(SignInAction.OnSignInClick) },
        )

        // Or Sign in With + 소셜 버튼
        SocialSignInSection(
            modifier = Modifier.padding(top = 20.dp),
            onGoogleClick = { onAction(SignInAction.OnGoogleClick) },
            onFacebookClick = { onAction(SignInAction.OnFacebookClick) },
        )

        // 회원가입
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 55.dp),
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "Don’t have an account? ",
                color = AppColors.black1,
                style = AppTextStyles.smallerTextBold,
            )
            Text(
                modifier = Modifier.clickable { onAction(SignInAction.OnSignUpClick) },
                text = "Sign up",
                color = AppColors.secondary100,
                style = AppTextStyles.smallerTextBold,
            )
        }
    }
}

// 인터랙티브 모드에서 입력해볼 수 있게 remember로 상태를 들고 있음
@Preview(showBackground = true)
@Composable
private fun SignInScreenPreview() {
    var state by remember { mutableStateOf(SignInState()) }

    SignInScreen(
        state = state,
        onAction = { action ->
            when (action) {
                is SignInAction.OnEmailChange -> state = state.copy(email = action.email)
                is SignInAction.OnPasswordChange -> state = state.copy(password = action.password)
                else -> Unit
            }
        },
    )
}

// 비밀번호 틀렸을 때 (에러 문구 표시)
@Preview(showBackground = true)
@Composable
private fun SignInScreenErrorPreview() {
    SignInScreen(
        state = SignInState(
            email = "test@test.com",
            password = "1234",
            error = UiText.StringResource(R.string.sign_in_invalid_credentials),
        ),
        onAction = {},
    )
}

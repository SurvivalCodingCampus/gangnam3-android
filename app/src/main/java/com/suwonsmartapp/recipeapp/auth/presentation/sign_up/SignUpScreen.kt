package com.suwonsmartapp.recipeapp.auth.presentation.sign_up

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.suwonsmartapp.recipeapp.auth.presentation.component.SocialSignInSection
import com.suwonsmartapp.recipeapp.core.presentation.component.button.AppButton
import com.suwonsmartapp.recipeapp.core.presentation.component.input.InputField
import com.suwonsmartapp.recipeapp.core.presentation.theme.AppColors
import com.suwonsmartapp.recipeapp.core.presentation.theme.AppTextStyles

// state + onAction만 받는 Screen (Preview 가능)
@Composable
fun SignUpScreen(
    state: SignUpState,
    onAction: (SignUpAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppColors.white)
            .safeDrawingPadding()
            .padding(horizontal = 30.dp)
    ) {
        // 타이틀
        Column(
            modifier = Modifier.padding(
                top = 10.dp,
                bottom = 20.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = "Create an account",
                color = AppColors.black1,
                style = AppTextStyles.largeTextBold,
            )
            Text(
                modifier = Modifier.width(195.dp),
                text = "Let’s help you set up your account, it won’t take long.",
                color = AppColors.label,
                style = AppTextStyles.smallerTextRegular,
            )
        }

        // 입력란
        Column(
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            InputField(
                label = "Name",
                placeholder = "Enter Name",
                value = state.name,
                onValueChange = { onAction(SignUpAction.OnNameChange(it)) },
            )
            InputField(
                label = "Email",
                placeholder = "Enter Email",
                value = state.email,
                onValueChange = { onAction(SignUpAction.OnEmailChange(it)) },
            )
            InputField(
                label = "Password",
                placeholder = "Enter Password",
                value = state.password,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                onValueChange = { onAction(SignUpAction.OnPasswordChange(it)) },
            )
            InputField(
                label = "Confirm Password",
                placeholder = "Retype Password",
                value = state.confirmPassword,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                onValueChange = { onAction(SignUpAction.OnConfirmPasswordChange(it)) },
            )
        }

        // 약관 동의
        Row(
            modifier = Modifier
                .padding(
                    top = 20.dp,
                    start = 10.dp,
                    bottom = 26.dp,
                )
                .clickable { onAction(SignUpAction.OnTermsClick) },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TermsCheckBox(isChecked = state.isTermsAccepted)
            Text(
                modifier = Modifier.padding(start = 5.dp),
                text = "Accept terms & Condition",
                color = AppColors.secondary100,
                style = AppTextStyles.smallerTextRegular,
            )
        }

        // 회원가입 버튼
        AppButton(
            text = "Sign Up",
            onClick = { onAction(SignUpAction.OnSignUpClick) },
        )

        // Or Sign in With + 소셜 버튼
        SocialSignInSection(
            modifier = Modifier.padding(top = 14.dp),
            onGoogleClick = { onAction(SignUpAction.OnGoogleClick) },
            onFacebookClick = { onAction(SignUpAction.OnFacebookClick) },
        )

        // 로그인으로 이동
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp),
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "Already a member? ",
                color = AppColors.black1,
                style = AppTextStyles.smallerTextBold,
            )
            Text(
                modifier = Modifier.clickable { onAction(SignUpAction.OnSignInClick) },
                text = "Sign In",
                color = AppColors.secondary100,
                style = AppTextStyles.smallerTextBold,
            )
        }
    }
}

@Composable
private fun TermsCheckBox(isChecked: Boolean) {
    val backgroundColor = if (isChecked) AppColors.secondary100 else AppColors.white

    Box(
        modifier = Modifier
            .size(17.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(backgroundColor)
            .border(
                width = 1.dp,
                color = AppColors.secondary100,
                shape = RoundedCornerShape(5.dp),
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (isChecked) {
            Icon(
                modifier = Modifier.size(13.dp),
                imageVector = Icons.Default.Check,
                contentDescription = "Checked",
                tint = AppColors.white,
            )
        }
    }
}

// 인터랙티브 모드에서 입력해볼 수 있게 remember로 상태를 들고 있음
@Preview(showBackground = true)
@Composable
private fun SignUpScreenPreview() {
    var state by remember { mutableStateOf(SignUpState()) }

    SignUpScreen(
        state = state,
        onAction = { action ->
            state = when (action) {
                is SignUpAction.OnNameChange -> state.copy(name = action.name)
                is SignUpAction.OnEmailChange -> state.copy(email = action.email)
                is SignUpAction.OnPasswordChange -> state.copy(password = action.password)
                is SignUpAction.OnConfirmPasswordChange -> state.copy(confirmPassword = action.confirmPassword)
                SignUpAction.OnTermsClick -> state.copy(isTermsAccepted = !state.isTermsAccepted)
                else -> state
            }
        },
    )
}

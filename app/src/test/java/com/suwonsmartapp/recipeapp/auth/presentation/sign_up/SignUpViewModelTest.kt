@file:Suppress("NonAsciiCharacters")

package com.suwonsmartapp.recipeapp.auth.presentation.sign_up

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.suwonsmartapp.recipeapp.core.testing.MainDispatcherExtension
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

class SignUpViewModelTest {
    @RegisterExtension
    val mainDispatcherExtension = MainDispatcherExtension()

    @Test
    fun `입력하면 상태에 반영된다`() {
        val viewModel = SignUpViewModel(SavedStateHandle())

        viewModel.onAction(SignUpAction.OnNameChange("Jega"))
        viewModel.onAction(SignUpAction.OnEmailChange("jega@test.com"))
        viewModel.onAction(SignUpAction.OnPasswordChange("1234"))
        viewModel.onAction(SignUpAction.OnConfirmPasswordChange("1234"))

        assertThat(viewModel.state.value).isEqualTo(
            SignUpState(name = "Jega", email = "jega@test.com", password = "1234", confirmPassword = "1234"),
        )
    }

    @Test
    fun `약관을 누를 때마다 동의 여부가 바뀐다`() {
        val viewModel = SignUpViewModel(SavedStateHandle())

        viewModel.onAction(SignUpAction.OnTermsClick)
        assertThat(viewModel.state.value.isTermsAccepted).isTrue()

        viewModel.onAction(SignUpAction.OnTermsClick)
        assertThat(viewModel.state.value.isTermsAccepted).isFalse()
    }

    @Test
    fun `이름, 이메일, 약관은 SavedStateHandle에 저장되고 비밀번호는 저장하지 않는다`() {
        val savedStateHandle = SavedStateHandle()
        val viewModel = SignUpViewModel(savedStateHandle)

        viewModel.onAction(SignUpAction.OnNameChange("Jega"))
        viewModel.onAction(SignUpAction.OnEmailChange("jega@test.com"))
        viewModel.onAction(SignUpAction.OnPasswordChange("1234"))
        viewModel.onAction(SignUpAction.OnTermsClick)

        assertThat(savedStateHandle.get<String>("name")).isEqualTo("Jega")
        assertThat(savedStateHandle.get<String>("email")).isEqualTo("jega@test.com")
        assertThat(savedStateHandle.get<Boolean>("isTermsAccepted")).isEqualTo(true)
        assertThat(savedStateHandle.get<String>("password")).isNull()
    }

    @Test
    fun `프로세스가 죽었다 살아나면 저장된 값으로 복원된다`() {
        val savedStateHandle = SavedStateHandle(
            mapOf("name" to "Jega", "email" to "jega@test.com", "isTermsAccepted" to true),
        )

        val viewModel = SignUpViewModel(savedStateHandle)

        assertThat(viewModel.state.value).isEqualTo(
            SignUpState(name = "Jega", email = "jega@test.com", isTermsAccepted = true),
        )
    }

    @Test
    fun `Sign Up을 누르면 메인 이동 이벤트가 온다`() = runTest {
        val viewModel = SignUpViewModel(SavedStateHandle())

        viewModel.events.test {
            viewModel.onAction(SignUpAction.OnSignUpClick)

            assertThat(awaitItem()).isEqualTo(SignUpEvent.NavigateToMain)
        }
    }

    @Test
    fun `Sign in을 누르면 로그인 이동 이벤트가 온다`() = runTest {
        val viewModel = SignUpViewModel(SavedStateHandle())

        viewModel.events.test {
            viewModel.onAction(SignUpAction.OnSignInClick)

            assertThat(awaitItem()).isEqualTo(SignUpEvent.NavigateToSignIn)
        }
    }
}

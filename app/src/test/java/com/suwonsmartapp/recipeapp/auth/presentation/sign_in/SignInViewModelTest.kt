@file:Suppress("NonAsciiCharacters")

package com.suwonsmartapp.recipeapp.auth.presentation.sign_in

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import com.suwonsmartapp.recipeapp.R
import com.suwonsmartapp.recipeapp.auth.data.datasources.AuthDataSource
import com.suwonsmartapp.recipeapp.auth.data.datasources.FakeAuthDataSource
import com.suwonsmartapp.recipeapp.auth.data.models.SignInRequestDto
import com.suwonsmartapp.recipeapp.auth.data.models.SignInResponseDto
import com.suwonsmartapp.recipeapp.auth.data.repositories.RemoteAuthRepository
import com.suwonsmartapp.recipeapp.core.network.Response
import com.suwonsmartapp.recipeapp.core.network.StatusCode
import com.suwonsmartapp.recipeapp.core.presentation.util.UiText
import com.suwonsmartapp.recipeapp.core.testing.MainDispatcherExtension
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

@OptIn(ExperimentalCoroutinesApi::class)
class SignInViewModelTest {
    @RegisterExtension
    val mainDispatcherExtension = MainDispatcherExtension(StandardTestDispatcher())

    // 기본은 qwer / 1234만 통과하는 가짜 로그인
    private fun viewModel(
        dataSource: AuthDataSource = FakeAuthDataSource(),
    ) = SignInViewModel(RemoteAuthRepository(dataSource))

    private fun SignInViewModel.input(email: String, password: String) {
        onAction(SignInAction.OnEmailChange(email))
        onAction(SignInAction.OnPasswordChange(password))
    }

    @Test
    fun `생성 직후에는 입력값이 비어있고 에러 문구가 없다`() {
        val viewModel = viewModel()

        assertThat(viewModel.state.value).isEqualTo(SignInState())
    }

    @Test
    fun `이메일과 비밀번호를 입력하면 상태에 반영된다`() {
        val viewModel = viewModel()

        viewModel.input(email = "qwer", password = "1234")

        assertThat(viewModel.state.value.email).isEqualTo("qwer")
        assertThat(viewModel.state.value.password).isEqualTo("1234")
    }

    @Test
    fun `계정이 맞으면 메인 이동 이벤트가 오고 에러 문구가 없다`() = runTest {
        val viewModel = viewModel()
        viewModel.input(email = "qwer", password = "1234")

        viewModel.events.test {
            viewModel.onAction(SignInAction.OnSignInClick)

            assertThat(awaitItem()).isEqualTo(SignInEvent.NavigateToMain)
        }
        assertThat(viewModel.state.value.error).isNull()
    }

    @Test
    fun `비밀번호가 틀리면 이동 이벤트 없이 에러 문구가 나온다`() = runTest {
        val viewModel = viewModel()
        viewModel.input(email = "qwer", password = "0000")

        viewModel.events.test {
            viewModel.onAction(SignInAction.OnSignInClick)
            advanceUntilIdle()

            expectNoEvents()
        }
        assertThat(viewModel.state.value.error)
            .isEqualTo(UiText.StringResource(R.string.sign_in_invalid_credentials))
    }

    @Test
    fun `에러가 난 뒤 다시 입력하면 에러 문구가 지워진다`() = runTest {
        val viewModel = viewModel()
        viewModel.input(email = "qwer", password = "0000")
        viewModel.onAction(SignInAction.OnSignInClick)
        advanceUntilIdle()
        assertThat(viewModel.state.value.error).isNotNull()

        viewModel.onAction(SignInAction.OnPasswordChange("1234"))

        assertThat(viewModel.state.value.error).isNull()
    }

    @Test
    fun `Sign up을 누르면 회원가입 이동 이벤트가 온다`() = runTest {
        val viewModel = viewModel()

        viewModel.events.test {
            viewModel.onAction(SignInAction.OnSignUpClick)

            assertThat(awaitItem()).isEqualTo(SignInEvent.NavigateToSignUp)
        }
    }

    // 항상 statusCode만 돌려주는 데이터소스
    private fun statusDataSource(statusCode: StatusCode) = object : AuthDataSource {
        override suspend fun signIn(request: SignInRequestDto): Response<SignInResponseDto> =
            Response(statusCode = statusCode)
    }

    // 해당 응답 코드로 로그인했을 때 나오는 에러 문구
    private fun TestScope.errorOf(statusCode: StatusCode): UiText? {
        val viewModel = viewModel(statusDataSource(statusCode))
        viewModel.onAction(SignInAction.OnSignInClick)
        advanceUntilIdle()
        return viewModel.state.value.error
    }

    @Test
    fun `401이면 계정이 틀렸다는 문구가 나온다`() = runTest {
        assertThat(errorOf(StatusCode.Unauthorized))
            .isEqualTo(UiText.StringResource(R.string.sign_in_invalid_credentials))
    }

    @Test
    fun `401이 아닌 4xx면 상태 코드에 맞는 공용 문구가 나온다`() = runTest {
        assertThat(errorOf(StatusCode.BadRequest)).isEqualTo(UiText.StringResource(R.string.error_bad_request))
        assertThat(errorOf(StatusCode.NotFound)).isEqualTo(UiText.StringResource(R.string.error_not_found))
    }

    @Test
    fun `서버 에러면 서버 문제 문구가 나온다`() = runTest {
        assertThat(errorOf(StatusCode.InternalServerError)).isEqualTo(UiText.StringResource(R.string.error_server))
    }

    @Test
    fun `성공인데 body가 없으면 응답 형식 오류 문구가 나온다`() = runTest {
        assertThat(errorOf(StatusCode.Ok)).isEqualTo(UiText.StringResource(R.string.error_serialization))
    }
}

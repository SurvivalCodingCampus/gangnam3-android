@file:Suppress("NonAsciiCharacters")

package com.suwonsmartapp.recipeapp.auth.presentation.splash

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.suwonsmartapp.recipeapp.core.connectivity.FakeConnectivityObserver
import com.suwonsmartapp.recipeapp.core.testing.MainDispatcherExtension
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

@OptIn(ExperimentalCoroutinesApi::class)
class SplashViewModelTest {
    // init에서 바로 네트워크 감지를 시작하므로, 구독을 먼저 걸어두려고 StandardTestDispatcher 사용
    @RegisterExtension
    val mainDispatcherExtension = MainDispatcherExtension(StandardTestDispatcher())

    @Test
    fun `진입 시 연결돼 있으면 버튼이 활성화되고 스낵바는 없다`() = runTest {
        val viewModel = SplashViewModel(FakeConnectivityObserver(initialConnected = true))

        viewModel.events.test {
            advanceUntilIdle()

            expectNoEvents()
        }
        assertThat(viewModel.state.value.isNetworkConnected).isTrue()
    }

    @Test
    fun `진입 시 끊겨 있으면 버튼이 비활성화되고 에러 스낵바가 뜬다`() = runTest {
        val viewModel = SplashViewModel(FakeConnectivityObserver(initialConnected = false))

        viewModel.events.test {
            assertThat(awaitItem()).isEqualTo(SplashEvent.ShowNetworkDisconnectedMessage)
        }
        assertThat(viewModel.state.value.isNetworkConnected).isFalse()
    }

    @Test
    fun `끊겼다가 다시 연결되면 버튼이 활성화되고 연결 스낵바가 뜬다`() = runTest {
        val observer = FakeConnectivityObserver(initialConnected = false)
        val viewModel = SplashViewModel(observer)

        viewModel.events.test {
            assertThat(awaitItem()).isEqualTo(SplashEvent.ShowNetworkDisconnectedMessage)

            observer.setConnected(true)

            assertThat(awaitItem()).isEqualTo(SplashEvent.ShowNetworkConnectedMessage)
        }
        assertThat(viewModel.state.value.isNetworkConnected).isTrue()
    }

    @Test
    fun `보는 중에 끊기면 버튼이 비활성화되고 에러 스낵바가 뜬다`() = runTest {
        val observer = FakeConnectivityObserver(initialConnected = true)
        val viewModel = SplashViewModel(observer)

        viewModel.events.test {
            advanceUntilIdle()
            observer.setConnected(false)

            assertThat(awaitItem()).isEqualTo(SplashEvent.ShowNetworkDisconnectedMessage)
            expectNoEvents()
        }
        assertThat(viewModel.state.value.isNetworkConnected).isFalse()
    }

    @Test
    fun `이벤트는 한 번 받으면 다시 구독해도 또 오지 않는다 (화면 회전)`() = runTest {
        val viewModel = SplashViewModel(FakeConnectivityObserver(initialConnected = false))

        // 첫 화면이 이벤트를 받고 회전으로 구독이 끝남
        viewModel.events.test {
            assertThat(awaitItem()).isEqualTo(SplashEvent.ShowNetworkDisconnectedMessage)
        }

        // 새 화면이 다시 구독해도 지난 이벤트는 오지 않음 (replay 0)
        viewModel.events.test {
            advanceUntilIdle()

            expectNoEvents()
        }
    }

    @Test
    fun `Start Cooking을 누르면 로그인 이동 이벤트가 온다`() = runTest {
        val viewModel = SplashViewModel(FakeConnectivityObserver(initialConnected = true))

        viewModel.events.test {
            advanceUntilIdle()
            viewModel.onAction(SplashAction.OnStartClick)

            assertThat(awaitItem()).isEqualTo(SplashEvent.NavigateToSignIn)
        }
    }
}

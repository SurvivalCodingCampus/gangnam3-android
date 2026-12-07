@file:Suppress("NonAsciiCharacters")

package com.suwonsmartapp.recipeapp.auth.presentation.splash

import com.suwonsmartapp.recipeapp.core.connectivity.FakeConnectivityObserver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SplashScreenViewModelTest {
    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `진입 시 연결돼 있으면 버튼이 활성화되고 스낵바는 없다`() = runTest {
        val viewModel = SplashScreenViewModel(FakeConnectivityObserver(initialConnected = true))
        val events = collectEvents(viewModel)
        advanceUntilIdle()

        assertThat(viewModel.state.value.isNetworkConnected).isTrue()
        assertThat(events).isEmpty()
    }

    @Test
    fun `진입 시 끊겨 있으면 버튼이 비활성화되고 에러 스낵바가 뜬다`() = runTest {
        val viewModel = SplashScreenViewModel(FakeConnectivityObserver(initialConnected = false))
        val events = collectEvents(viewModel)
        advanceUntilIdle()

        assertThat(viewModel.state.value.isNetworkConnected).isFalse()
        assertThat(events).containsExactly(SplashEvent.ShowNetworkDisconnectedMessage)
    }

    @Test
    fun `끊겼다가 다시 연결되면 버튼이 활성화되고 연결 스낵바가 뜬다`() = runTest {
        val observer = FakeConnectivityObserver(initialConnected = false)
        val viewModel = SplashScreenViewModel(observer)
        val events = collectEvents(viewModel)
        advanceUntilIdle()

        observer.setConnected(true)
        advanceUntilIdle()

        assertThat(viewModel.state.value.isNetworkConnected).isTrue()
        assertThat(events).containsExactly(
            SplashEvent.ShowNetworkDisconnectedMessage,
            SplashEvent.ShowNetworkConnectedMessage,
        )
    }

    @Test
    fun `보는 중에 끊기면 버튼이 비활성화되고 에러 스낵바가 뜬다`() = runTest {
        val observer = FakeConnectivityObserver(initialConnected = true)
        val viewModel = SplashScreenViewModel(observer)
        val events = collectEvents(viewModel)
        advanceUntilIdle()

        observer.setConnected(false)
        advanceUntilIdle()

        assertThat(viewModel.state.value.isNetworkConnected).isFalse()
        assertThat(events).containsExactly(SplashEvent.ShowNetworkDisconnectedMessage)
    }

    @Test
    fun `화면이 구독하기 전에 보낸 이벤트도 받는다`() = runTest {
        val viewModel = SplashScreenViewModel(FakeConnectivityObserver(initialConnected = false))
        advanceUntilIdle() // 구독 전에 이벤트 발생

        val events = collectEvents(viewModel) // 늦게 구독
        advanceUntilIdle()

        assertThat(events).containsExactly(SplashEvent.ShowNetworkDisconnectedMessage)
    }

    @Test
    fun `이벤트는 한 번 받으면 다시 구독해도 또 오지 않는다 (화면 회전)`() = runTest {
        val viewModel = SplashScreenViewModel(FakeConnectivityObserver(initialConnected = false))
        val firstScreen = mutableListOf<SplashEvent>()
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.event.toList(firstScreen)
        }
        advanceUntilIdle()
        job.cancel() // 화면 회전으로 기존 화면의 구독이 끝남

        val secondScreen = collectEvents(viewModel) // 새 화면이 다시 구독
        advanceUntilIdle()

        assertThat(firstScreen).containsExactly(SplashEvent.ShowNetworkDisconnectedMessage)
        assertThat(secondScreen).isEmpty()
    }

    @Test
    fun `Start Cooking을 누르면 StartButtonClick 이벤트가 온다`() = runTest {
        val viewModel = SplashScreenViewModel(FakeConnectivityObserver(initialConnected = true))
        val events = collectEvents(viewModel)
        advanceUntilIdle()

        viewModel.onAction(SplashAction.StartClick)
        advanceUntilIdle()

        assertThat(events).containsExactly(SplashEvent.StartButtonClick)
    }

    // backgroundScope: 테스트가 끝나면 자동으로 수집 취소
    private fun TestScope.collectEvents(viewModel: SplashScreenViewModel): List<SplashEvent> {
        val events = mutableListOf<SplashEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.event.toList(events)
        }
        return events
    }
}

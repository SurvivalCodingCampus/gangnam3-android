package com.suwonsmartapp.recipeapp.core.testing

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.extension.AfterEachCallback
import org.junit.jupiter.api.extension.BeforeEachCallback
import org.junit.jupiter.api.extension.ExtensionContext

// JVM 테스트에는 Android Main Looper가 없어서 Dispatchers.Main을 테스트 디스패처로 바꿔 끼움
// JUnit5용 MainDispatcherRule: @RegisterExtension으로 등록하면 테스트마다 setMain / resetMain
// runTest는 Main이 TestDispatcher면 같은 스케줄러(가상 시계)를 씀 -> advanceUntilIdle()로 ViewModel 코루틴도 진행됨
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherExtension(
    val testDispatcher: TestDispatcher = UnconfinedTestDispatcher(),
) : BeforeEachCallback, AfterEachCallback {
    override fun beforeEach(context: ExtensionContext) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun afterEach(context: ExtensionContext) {
        Dispatchers.resetMain()
    }
}

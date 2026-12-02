package com.suwonsmartapp.recipeapp.data

import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** 어댑터의 값 변환과 조회 실패 처리를 검증한다. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RoomPracticeRepositoryTest {
    @Test
    fun `북마크 조회가 실패해도 마지막 북마크로 목록을 유지한다`() = runTest {
        val bookmarks = flow {
            emit(listOf("r2"))
            error("북마크 오류")
        }

        val recipes = RoomPracticeRepository(flowOf(sampleRecipes), bookmarks).observeRecipes().last()

        assertEquals(listOf("r2"), recipes.filter { it.isBookmarked }.map { it.sourceId })
        assertEquals(sampleRecipes.map { it.id }, recipes.map { it.sourceId })
        assertEquals("20 min", recipes.first().cookingTime)
    }

    @Test
    fun `레시피 조회 실패는 화면이 알 수 있도록 전달된다`() = runTest {
        var failed = false

        RoomPracticeRepository(flow { error("DB 오류") }, flowOf(emptyList()))
            .observeRecipes().catch { failed = true }.toList()

        assertTrue(failed)
    }
}

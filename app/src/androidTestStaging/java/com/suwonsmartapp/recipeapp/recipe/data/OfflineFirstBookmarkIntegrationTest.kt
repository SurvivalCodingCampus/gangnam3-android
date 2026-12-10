package com.suwonsmartapp.recipeapp.recipe.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.suwonsmartapp.recipeapp.core.domain.DataError
import com.suwonsmartapp.recipeapp.core.domain.Result
import com.suwonsmartapp.recipeapp.core.network.StatusCode
import com.suwonsmartapp.recipeapp.core.sync.SyncRequester
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeBookmarkDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeRecipeDataSource
import com.suwonsmartapp.recipeapp.recipe.data.local.BookmarkDao
import com.suwonsmartapp.recipeapp.recipe.data.local.RecipeDatabase
import com.suwonsmartapp.recipeapp.recipe.data.mappers.toDto
import com.suwonsmartapp.recipeapp.recipe.data.repositories.OfflineFirstBookmarkRepository
import com.suwonsmartapp.recipeapp.recipe.data.repositories.RemoteRecipeRepository
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.GetRecipeUseCase
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.GetSavedRecipesUseCase
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.ToggleBookmarkUseCase
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

// 통합 테스트: Room(in-memory DB) + 서버(Fake) -> OfflineFirstBookmarkRepository -> UseCase
// - in-memory DB는 파일을 안 만들고 메모리에만 있어서 테스트가 끝나면 사라짐
// - 서버의 statusCode를 바꿔서 오프라인/온라인을 흉내냄
// - WorkManager 대신 sync()를 직접 불러서 동기화를 확인 (WorkManager는 "언제 부를지"만 담당)
// 실행: ./gradlew connectedStagingDebugAndroidTest (에뮬레이터/기기 필요, API 26 이상)
class OfflineFirstBookmarkIntegrationTest {
    private lateinit var database: RecipeDatabase
    private lateinit var bookmarkDao: BookmarkDao
    private lateinit var server: FakeBookmarkDataSource
    private lateinit var bookmarkRepository: OfflineFirstBookmarkRepository
    private val recipeRepository = RemoteRecipeRepository(FakeRecipeDataSource())
    private lateinit var getSavedRecipes: GetSavedRecipesUseCase
    private lateinit var toggleBookmark: ToggleBookmarkUseCase

    // 동기화 요청 횟수만 세는 가짜 (실제 WorkManager는 안 씀)
    private var syncRequestCount = 0

    @BeforeEach
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            RecipeDatabase::class.java,
        ).build()
        bookmarkDao = database.bookmarkDao()

        // 서버에는 처음에 북마크가 없음
        server = FakeBookmarkDataSource(initialBookmarkIds = emptySet())
        bookmarkRepository = OfflineFirstBookmarkRepository(
            bookmarkDao = bookmarkDao,
            remoteDataSource = server,
            syncRequester = SyncRequester { syncRequestCount++ },
        )
        getSavedRecipes = GetSavedRecipesUseCase(bookmarkRepository)
        toggleBookmark = ToggleBookmarkUseCase(bookmarkRepository, GetRecipeUseCase(recipeRepository))
    }

    @AfterEach
    fun tearDown() {
        database.close()
    }

    private fun goOffline() {
        server.statusCode = StatusCode.ServiceUnavailable
    }

    private fun goOnline() {
        server.statusCode = StatusCode.Ok
    }

    // Flow에서 지금 목록 하나만 꺼내서 id로 봄
    private suspend fun savedIds() = getSavedRecipes.execute().first().map { it.id }

    // 서버를 직접 조회 (확인하려고 잠깐 온라인으로 바꿨다가 원래대로)
    private suspend fun serverIds(): Set<Long> {
        val before = server.statusCode
        goOnline()
        val ids = server.getBookmarkIds().body.orEmpty().toSet()
        server.statusCode = before
        return ids
    }

    private suspend fun unsyncedIds() = bookmarkDao.getUnsyncedRecipes().map { it.id }.toSet()

    // ---------- 읽기 (Room + Flow) ----------

    @Test
    fun 처음에는_저장된_레시피가_없다() = runTest {
        assertEquals(emptyList<Long>(), savedIds())
    }

    @Test
    fun 북마크하면_구독_중인_Flow로_새_목록이_온다() = runTest {
        // 먼저 구독해두고 (비어있지 않은 목록이 올 때까지 기다림)
        val nextList = async { getSavedRecipes.execute().first { it.isNotEmpty() } }

        toggleBookmark.execute(1L)

        assertEquals(listOf(1L), nextList.await().map { it.id })
    }

    @Test
    fun 저장된_레시피는_원본과_내용이_같다() = runTest {
        toggleBookmark.execute(1L)

        val saved = getSavedRecipes.execute().first().single()
        val original = (recipeRepository.getRecipes() as Result.Success).data.first { it.id == 1L }

        // 이름, 셰프, 재료 목록까지 전부 같아야 함
        assertEquals(original, saved)
    }

    @Test
    fun 카테고리로_저장된_레시피를_걸러서_가져온다() = runTest {
        toggleBookmark.execute(1L) // Indian
        toggleBookmark.execute(3L) // Chinese

        // 대소문자가 달라도 찾아짐
        val recipes = bookmarkRepository.getBookmarkedRecipes(category = "chinese").first()

        assertEquals(listOf(3L), recipes.map { it.id })
    }

    @Test
    fun 없는_레시피를_북마크하면_에러가_나고_저장되지_않는다() = runTest {
        val result = toggleBookmark.execute(999L)

        assertEquals(Result.Error(DataError.Network.NOT_FOUND), result)
        assertEquals(emptyList<Long>(), savedIds())
    }

    // ---------- 쓰기 (Lazy write) ----------

    @Test
    fun 북마크하면_Room에_먼저_저장되고_동기화를_요청한다() = runTest {
        toggleBookmark.execute(1L)

        assertEquals(listOf(1L), savedIds())
        assertEquals(setOf(1L), unsyncedIds()) // 서버에는 아직 안 보냄
        assertEquals(emptySet<Long>(), serverIds())
        assertEquals(1, syncRequestCount)
    }

    @Test
    fun 해제하면_목록에서_바로_빠지고_동기화를_요청한다() = runTest {
        toggleBookmark.execute(1L)
        bookmarkRepository.sync()

        toggleBookmark.execute(1L)

        assertEquals(emptyList<Long>(), savedIds())
        assertEquals(setOf(1L), unsyncedIds()) // 삭제 대기
        assertEquals(setOf(1L), serverIds()) // 서버에는 아직 남아있음
        assertEquals(2, syncRequestCount)
    }

    // ---------- 동기화 (WorkManager가 부르는 sync) ----------

    @Test
    fun 동기화하면_대기_중인_추가와_해제를_서버로_보낸다() = runTest {
        toggleBookmark.execute(1L)
        toggleBookmark.execute(2L)
        bookmarkRepository.sync()
        toggleBookmark.execute(1L) // 해제
        toggleBookmark.execute(3L) // 추가

        val isSuccess = bookmarkRepository.sync()

        assertTrue(isSuccess)
        assertEquals(setOf(2L, 3L), serverIds())
        assertEquals(emptySet<Long>(), unsyncedIds())
        assertEquals(setOf(2L, 3L), savedIds().toSet())
    }

    @Test
    fun 오프라인이면_동기화가_실패하고_Room은_그대로_남는다() = runTest {
        goOffline()
        toggleBookmark.execute(1L)

        val isSuccess = bookmarkRepository.sync()

        assertFalse(isSuccess) // -> WorkManager가 나중에 다시 실행
        assertEquals(listOf(1L), savedIds())
        assertEquals(setOf(1L), unsyncedIds())
    }

    @Test
    fun 오프라인에서_바꾼_것은_온라인이_되면_서버로_간다() = runTest {
        goOffline()
        toggleBookmark.execute(1L)
        bookmarkRepository.sync() // 실패

        goOnline()
        val isSuccess = bookmarkRepository.sync() // WorkManager 재시도

        assertTrue(isSuccess)
        assertEquals(setOf(1L), serverIds())
        assertEquals(emptySet<Long>(), unsyncedIds())
    }

    @Test
    fun 동기화하면_서버에서_추가된_북마크를_가져온다() = runTest {
        // 다른 기기에서 북마크한 상황
        server.addBookmark(recipeDto(3L))

        bookmarkRepository.sync()

        assertEquals(listOf(3L), savedIds())
    }

    @Test
    fun 동기화하면_서버에서_해제된_북마크를_Room에서도_지운다() = runTest {
        toggleBookmark.execute(1L)
        bookmarkRepository.sync()

        // 다른 기기에서 해제한 상황
        server.removeBookmark(1L)
        bookmarkRepository.sync()

        assertEquals(emptyList<Long>(), savedIds())
    }

    // 테스트용: id로 레시피 DTO 찾기 (서버에 직접 넣을 때 씀)
    private suspend fun recipeDto(id: Long) =
        (recipeRepository.getRecipes() as Result.Success).data.first { it.id == id }.toDto()
}

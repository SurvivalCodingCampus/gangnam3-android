package com.suwonsmartapp.recipeapp.recipe.data.repositories

import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.core.network.safeCall
import com.suwonsmartapp.recipeapp.core.sync.SyncRequester
import com.suwonsmartapp.recipeapp.recipe.data.datasources.BookmarkDataSource
import com.suwonsmartapp.recipeapp.recipe.data.local.BookmarkDao
import com.suwonsmartapp.recipeapp.recipe.data.local.SavedRecipeEntity
import com.suwonsmartapp.recipeapp.recipe.data.local.toDto
import com.suwonsmartapp.recipeapp.recipe.data.local.toEntity
import com.suwonsmartapp.recipeapp.recipe.data.mappers.toDto
import com.suwonsmartapp.recipeapp.recipe.data.mappers.toModel
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Recipe
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.BookmarkRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Offline-first 북마크 저장소 (공식 가이드 방식)
// - 읽기: Room에서만, Flow로 -> Room이 바뀌면 화면이 자동으로 갱신됨
// - 쓰기(Lazy write): Room에 먼저 쓰고 "동기화 대기"로 표시 -> WorkManager에 동기화 요청
// - 동기화(sync): WorkManager가 네트워크 연결됐을 때 부름
class OfflineFirstBookmarkRepository(
    private val bookmarkDao: BookmarkDao,
    private val remoteDataSource: BookmarkDataSource,
    private val syncRequester: SyncRequester,
) : BookmarkRepository {
    override fun getBookmarkedRecipes(category: String?): Flow<List<Recipe>> {
        val savedRecipes = if (category == null) {
            bookmarkDao.observeSavedRecipes()
        } else {
            bookmarkDao.observeSavedRecipesByCategory(category)
        }
        return savedRecipes.map { entities -> entities.map { it.toDto().toModel() } }
    }

    override suspend fun getBookmarkIds(): Set<Long> {
        return bookmarkDao.getSavedRecipeIds().toSet()
    }

    override suspend fun addBookmark(recipe: Recipe) {
        bookmarkDao.insert(recipe.toDto().toEntity(isSynced = false))
        syncRequester.requestSync()
    }

    override suspend fun removeBookmark(recipeId: Long) {
        bookmarkDao.markDeleted(recipeId)
        syncRequester.requestSync()
    }

    // 서버와 동기화 (성공하면 true, 서버 실패면 false -> WorkManager가 나중에 다시 실행)
    // 1. 대기 중인 변경을 서버로 보냄 (push)
    // 2. 서버 목록을 받아서 Room에 반영 (pull) -> 다른 기기에서 바꾼 것도 들어옴
    suspend fun sync(): Boolean {
        for (entity in bookmarkDao.getUnsyncedRecipes()) {
            val isSuccess = push(entity)
            if (!isSuccess) return false
        }

        val remoteResult = safeCall(
            request = { remoteDataSource.getBookmarkedRecipes() },
            transform = { body -> body.recipes },
        )
        val remoteRecipes = when (remoteResult) {
            is Result.Success -> remoteResult.value
            is Result.Error -> return false
        }

        // 그 사이 사용자가 바꾼(아직 못 보낸) 레시피는 서버 목록으로 덮어쓰지 않음
        val unsyncedIds = bookmarkDao.getUnsyncedRecipes().map { it.id }.toSet()
        val recipesToSave = remoteRecipes.filter { it.id != null && it.id !in unsyncedIds }

        bookmarkDao.deleteSyncedNotIn(recipesToSave.mapNotNull { it.id })
        recipesToSave.forEach { bookmarkDao.insert(it.toEntity(isSynced = true)) }
        return true
    }

    // 대기 중인 변경 하나를 서버로 보냄 -> 성공하면 Room 정리
    private suspend fun push(entity: SavedRecipeEntity): Boolean {
        val result = if (entity.isDeleted) {
            safeCall(request = { remoteDataSource.removeBookmark(entity.id) }, transform = {})
        } else {
            safeCall(request = { remoteDataSource.addBookmark(entity.toDto()) }, transform = {})
        }
        if (result is Result.Error) return false

        if (entity.isDeleted) {
            bookmarkDao.delete(entity.id) // 서버에서도 지웠으니 진짜 삭제
        } else {
            bookmarkDao.markSynced(entity.id)
        }
        return true
    }
}

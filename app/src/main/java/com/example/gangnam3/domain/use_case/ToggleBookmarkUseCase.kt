package com.example.gangnam3.domain.use_case

import com.example.gangnam3.core.util.Result
import com.example.gangnam3.domain.repository.BookmarkRepository

class ToggleBookmarkUseCase(
    private val bookmarkRepository: BookmarkRepository
) {
    suspend fun execute(recipeId: Int): Result<Unit> {
        return try {
            bookmarkRepository.toggleBookmark(recipeId)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(
                message = "북마크 상태를 변경하지 못했습니다: ${e.message}",
                throwable = e
            )
        }
    }
}
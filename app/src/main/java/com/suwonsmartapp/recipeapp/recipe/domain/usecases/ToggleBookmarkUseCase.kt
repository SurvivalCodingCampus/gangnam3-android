package com.suwonsmartapp.recipeapp.recipe.domain.usecases

import com.suwonsmartapp.recipeapp.core.network.NetworkError
import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.BookmarkRepository
import javax.inject.Inject

// 북마크돼 있으면 해제, 아니면 추가
// 성공하면 바뀐 뒤의 북마크 여부를 돌려줌
class ToggleBookmarkUseCase @Inject constructor(
    private val bookmarkRepository: BookmarkRepository,
) {
    suspend operator fun invoke(recipeId: Long): Result<Boolean, NetworkError> {
        val bookmarkIds = when (val result = bookmarkRepository.getBookmarkIds()) {
            is Result.Success -> result.value
            is Result.Error -> return result
        }

        val isBookmarked = recipeId in bookmarkIds
        val result = if (isBookmarked) {
            bookmarkRepository.removeBookmark(recipeId)
        } else {
            bookmarkRepository.addBookmark(recipeId)
        }

        return when (result) {
            is Result.Success -> Result.Success(!isBookmarked)
            is Result.Error -> result
        }
    }
}

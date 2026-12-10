package com.suwonsmartapp.recipeapp.recipe.domain.usecases

import com.suwonsmartapp.recipeapp.core.domain.DataError
import com.suwonsmartapp.recipeapp.core.domain.Result
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.BookmarkRepository

// 북마크돼 있으면 해제, 아니면 레시피를 찾아서 통째로 저장
// 성공하면 바뀐 뒤의 북마크 여부를 돌려줌 (레시피를 못 찾으면 NOT_FOUND)
class ToggleBookmarkUseCase(
    private val bookmarkRepository: BookmarkRepository,
    private val getRecipeUseCase: GetRecipeUseCase,
) {
    suspend fun execute(recipeId: Long): Result<Boolean, DataError.Network> {
        // 이미 북마크돼 있으면 해제
        if (recipeId in bookmarkRepository.getBookmarkIds()) {
            bookmarkRepository.removeBookmark(recipeId)
            return Result.Success(false)
        }

        // 저장할 레시피 정보를 찾아옴
        val recipe = when (val result = getRecipeUseCase.execute(recipeId)) {
            is Result.Success -> result.data
            is Result.Error -> return result
        }

        bookmarkRepository.addBookmark(recipe)
        return Result.Success(true)
    }
}

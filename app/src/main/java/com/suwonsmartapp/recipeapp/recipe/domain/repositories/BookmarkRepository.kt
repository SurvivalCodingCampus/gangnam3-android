package com.suwonsmartapp.recipeapp.recipe.domain.repositories

import com.suwonsmartapp.recipeapp.recipe.domain.entities.Recipe
import kotlinx.coroutines.flow.Flow

// 북마크는 기기(Room)가 기준이라 서버 오류가 화면까지 오지 않음 -> Result 대신 값을 바로 돌려줌
interface BookmarkRepository {
    // 북마크한 레시피 목록 (category를 안 넘기면 전체)
    // 북마크가 바뀌면 새 목록을 자동으로 보내줌
    fun getBookmarkedRecipes(category: String? = null): Flow<List<Recipe>>

    // 북마크한 레시피 id 목록
    suspend fun getBookmarkIds(): Set<Long>

    // 레시피를 통째로 저장
    suspend fun addBookmark(recipe: Recipe)

    suspend fun removeBookmark(recipeId: Long)
}

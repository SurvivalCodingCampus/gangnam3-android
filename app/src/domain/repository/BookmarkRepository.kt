package com.example.gangnam3.domain.repository

interface BookmarkRepository {
    suspend fun getSavedRecipeIds(): List<Int>
    suspend fun toggleBookmark(recipeId: Int)
    suspend fun removeBookmark(recipeId: Int)
    suspend fun isBookmarked(recipeId: Int): Boolean
}
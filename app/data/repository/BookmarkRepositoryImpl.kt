package com.example.gangnam3.data.repository

import com.example.gangnam3.domain.repository.BookmarkRepository

class BookmarkRepositoryImpl(
    initialSavedIds: Set<Int> = setOf(1, 2, 3, 4)
) : BookmarkRepository {

    private val savedIds = initialSavedIds.toMutableSet()

    override suspend fun getSavedRecipeIds(): List<Int> {
        return savedIds.toList()
    }

    override suspend fun toggleBookmark(recipeId: Int) {
        if (!savedIds.add(recipeId)) {
            savedIds.remove(recipeId)
        }
    }

    override suspend fun removeBookmark(recipeId: Int) {
        savedIds.remove(recipeId)
    }

    override suspend fun isBookmarked(recipeId: Int): Boolean {
        return recipeId in savedIds
    }
}
package com.suwonsmartapp.recipeapp.data.repository

import com.suwonsmartapp.recipeapp.domain.repository.BookmarkRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// 메모리에만 저장한다 (앱을 종료하면 사라진다)
class BookmarkRepositoryImpl(
    initialIds: Set<String> = emptySet(),
) : BookmarkRepository {
    private val _bookmarkedIds = MutableStateFlow(initialIds)
    override val bookmarkedIds: StateFlow<Set<String>> = _bookmarkedIds.asStateFlow()

    override fun toggle(recipeId: String) {
        _bookmarkedIds.update { ids ->
            if (recipeId in ids) ids - recipeId else ids + recipeId
        }
    }
}

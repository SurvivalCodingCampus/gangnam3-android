package com.suwonsmartapp.recipeapp.domain.repository

import kotlinx.coroutines.flow.StateFlow

// 북마크한 레시피 id 를 여러 화면이 함께 쓰기 위한 저장소
interface BookmarkRepository {
    val bookmarkedIds: StateFlow<Set<String>>

    // 북마크가 되어 있으면 해제, 아니면 추가
    fun toggle(recipeId: String)
}

package com.suwonsmartapp.recipeapp.core.di

import com.suwonsmartapp.recipeapp.recipe.data.datasources.BookmarkDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeBookmarkDataSource
import org.koin.dsl.module

// staging flavor 전용 북마크 서버 (src/staging 소스셋)
// 아직 실서버가 없어서 Fake 사용 -> 실서버가 생기면 여기만 바꾸면 됨
// (Room 저장과 동기화는 모든 flavor가 같음: databaseModule, repositoryModule)
val bookmarkModule = module {
    single<BookmarkDataSource> { FakeBookmarkDataSource() }
}

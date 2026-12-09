package com.suwonsmartapp.recipeapp.core.di

import androidx.room.Room
import com.suwonsmartapp.recipeapp.core.sync.BookmarkSyncWorker
import com.suwonsmartapp.recipeapp.core.sync.SyncRequester
import com.suwonsmartapp.recipeapp.core.sync.WorkManagerSyncRequester
import com.suwonsmartapp.recipeapp.recipe.data.local.RecipeDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.dsl.workerOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

// 여러 기능이 같이 쓰는 데이터 계층 (Room DB, 백그라운드 동기화)
val coreDataModule = module {
    // Room DB (recipe.db 파일) -> 앱을 꺼도 데이터가 남아있음
    // 빌더(팩터리 메서드) 호출이라 람다로 등록
    single {
        Room.databaseBuilder(
            androidContext(),
            RecipeDatabase::class.java,
            "recipe.db",
        ).build()
    }
    single { get<RecipeDatabase>().bookmarkDao() }

    singleOf(::WorkManagerSyncRequester) bind SyncRequester::class
    // Worker도 생성자로 의존성을 받음 (KoinWorkerFactory가 만들어 줌)
    workerOf(::BookmarkSyncWorker)
}

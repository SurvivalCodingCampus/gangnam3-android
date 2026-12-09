package com.suwonsmartapp.recipeapp

import android.app.Application
import com.suwonsmartapp.recipeapp.core.di.bookmarkModule
import com.suwonsmartapp.recipeapp.core.di.databaseModule
import com.suwonsmartapp.recipeapp.core.di.networkModule
import com.suwonsmartapp.recipeapp.core.di.repositoryModule
import com.suwonsmartapp.recipeapp.core.di.useCaseModule
import com.suwonsmartapp.recipeapp.core.di.viewModelModule
import com.suwonsmartapp.recipeapp.core.sync.SyncRequester
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class RecipeApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        val koin = startKoin {
            androidLogger()
            androidContext(this@RecipeApplication)
            modules(networkModule, bookmarkModule, databaseModule, repositoryModule, useCaseModule, viewModelModule)
        }.koin

        // 앱이 시작되면 서버와 동기화 요청 (네트워크가 연결되면 WorkManager가 실행)
        koin.get<SyncRequester>().requestSync()
    }
}

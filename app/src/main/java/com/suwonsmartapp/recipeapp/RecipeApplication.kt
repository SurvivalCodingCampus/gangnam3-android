package com.suwonsmartapp.recipeapp

import android.app.Application
import com.suwonsmartapp.recipeapp.auth.di.authDataModule
import com.suwonsmartapp.recipeapp.auth.di.authPresentationModule
import com.suwonsmartapp.recipeapp.core.di.bookmarkModule
import com.suwonsmartapp.recipeapp.core.di.coreDataModule
import com.suwonsmartapp.recipeapp.core.di.networkModule
import com.suwonsmartapp.recipeapp.core.sync.SyncRequester
import com.suwonsmartapp.recipeapp.profile.di.profileDataModule
import com.suwonsmartapp.recipeapp.recipe.di.recipeDataModule
import com.suwonsmartapp.recipeapp.recipe.di.recipeDomainModule
import com.suwonsmartapp.recipeapp.recipe.di.recipePresentationModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.androidx.workmanager.koin.workManagerFactory
import org.koin.core.context.startKoin

class RecipeApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        val koin = startKoin {
            androidLogger()
            androidContext(this@RecipeApplication)
            // Worker를 Koin으로 생성 (매니페스트에서 기본 WorkManager 초기화를 꺼둠)
            workManagerFactory()
            modules(
                // 코어 (networkModule, bookmarkModule은 flavor별 소스셋에 있음)
                networkModule,
                bookmarkModule,
                coreDataModule,
                // 기능
                authDataModule,
                authPresentationModule,
                profileDataModule,
                recipeDataModule,
                recipeDomainModule,
                recipePresentationModule,
            )
        }.koin

        // 앱이 시작되면 서버와 동기화 요청 (네트워크가 연결되면 WorkManager가 실행)
        // 진입점(Application)이라 여기서만 get()으로 꺼내 씀
        koin.get<SyncRequester>().requestSync()
    }
}

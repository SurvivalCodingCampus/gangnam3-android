package com.suwonsmartapp.recipeapp

import android.app.Application
import com.suwonsmartapp.recipeapp.core.di.networkModule
import com.suwonsmartapp.recipeapp.core.di.repositoryModule
import com.suwonsmartapp.recipeapp.core.di.useCaseModule
import com.suwonsmartapp.recipeapp.core.di.viewModelModule
import com.suwonsmartapp.recipeapp.data.repository.CounterRepositoryImpl
import com.suwonsmartapp.recipeapp.domain.repository.CounterRepository
import com.suwonsmartapp.recipeapp.domain.repository.RecipeRepository
import com.suwonsmartapp.recipeapp.domain.use_case.GetSavedRecipesUseCase
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class RecipeApplication : Application() {
    // use case 들
    val getSavedRecipesUseCase: GetSavedRecipesUseCase by inject()

    // repository 들
    val counterRepository: CounterRepository by lazy {
        CounterRepositoryImpl()
    }

    // 아직 Koin으로 옮기지 않은 Factory/화면에서 쓰는 레포지토리도 Koin 컨테이너에서 가져옵니다.
    // (flavor에 따라 Fake 또는 서버 레포지토리가 들어옴)
    val recipeRepository: RecipeRepository by inject()

    override fun onCreate() {
        super.onCreate()

        // 의존성 주입하는 부분
        startKoin {
            androidLogger()
            androidContext(this@RecipeApplication)

            modules(
                networkModule,
                repositoryModule,
                useCaseModule,
                viewModelModule,
            )
        }
    }
}

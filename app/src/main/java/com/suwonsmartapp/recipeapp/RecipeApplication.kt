package com.suwonsmartapp.recipeapp

import android.app.Application
import com.suwonsmartapp.recipeapp.core.di.repositoryTestModule
import com.suwonsmartapp.recipeapp.core.di.useCaseModule
import com.suwonsmartapp.recipeapp.core.di.viewModelModule
import com.suwonsmartapp.recipeapp.domain.repository.BookmarkRepository
import com.suwonsmartapp.recipeapp.domain.repository.CounterRepository
import com.suwonsmartapp.recipeapp.domain.repository.CounterRepositoryImpl
import com.suwonsmartapp.recipeapp.domain.repository.RecipeRepository
import com.suwonsmartapp.recipeapp.data.repository.FakeRecipeRepository
import com.suwonsmartapp.recipeapp.domain.use_case.GetSavedRecipesUseCase
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class RecipeApplication : Application() {
    // use case 들
    val getSavedRecipesUseCase by lazy {
        GetSavedRecipesUseCase(recipeRepository)
    }

    // repository 들
    val counterRepository: CounterRepository by lazy {
        CounterRepositoryImpl()
    }

    val recipeRepository: RecipeRepository by lazy {
        FakeRecipeRepository()
    }

    // Koin 이 만든 것과 같은 인스턴스를 써야 화면끼리 북마크가 공유된다
    val bookmarkRepository: BookmarkRepository by inject()

    // 의존성 주입
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger()
            androidContext(this@RecipeApplication)

            modules(
                repositoryTestModule,
                useCaseModule,
                viewModelModule,
            )
        }
    }
}

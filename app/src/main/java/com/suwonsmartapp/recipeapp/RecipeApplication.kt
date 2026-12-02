package com.suwonsmartapp.recipeapp

import android.app.Application
import com.suwonsmartapp.recipeapp.data.repository.CounterRepository
import com.suwonsmartapp.recipeapp.data.repository.CounterRepositoryImpl
import com.suwonsmartapp.recipeapp.data.repository.RecipeRepository
import com.suwonsmartapp.recipeapp.data.repository.FakeRecipeRepository
import com.suwonsmartapp.recipeapp.domain.usecase.GetSavedRecipesUseCase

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

    // 의존성 주입
    override fun onCreate() {
        super.onCreate()
    }
}

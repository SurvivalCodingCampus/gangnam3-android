package com.suwonsmartapp.recipeapp.core.di

import androidx.room.Room
import com.suwonsmartapp.recipeapp.recipe.data.local.RecipeDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

// Room DB (recipe.db 파일) -> 앱을 꺼도 데이터가 남아있음
val databaseModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            RecipeDatabase::class.java,
            "recipe.db",
        ).build()
    }
    single { get<RecipeDatabase>().bookmarkDao() }
}

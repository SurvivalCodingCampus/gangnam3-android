package com.suwonsmartapp.recipeapp.core.di

import com.suwonsmartapp.recipeapp.BuildConfig
import com.suwonsmartapp.recipeapp.data.repository.FakeRecipeRepository
import com.suwonsmartapp.recipeapp.data.repository.RecipeRepositoryImpl
import com.suwonsmartapp.recipeapp.domain.repository.RecipeRepository
import org.koin.core.qualifier.named
import org.koin.dsl.module

val BASE_URL = named("baseUrl")

/**
 * 네트워크 설정. 서버 주소는 build.gradle.kts의 flavor별 BASE_URL에서 옵니다.
 */
val networkModule = module {
    single(BASE_URL) { BuildConfig.BASE_URL }
}

/**
 * dev: Fake 레포지토리 / staging, prod: 서버와 통신하는 레포지토리
 */
val repositoryModule = module {
    single<RecipeRepository> {
        if (BuildConfig.USE_FAKE_REPOSITORY) {
            FakeRecipeRepository()
        } else {
            RecipeRepositoryImpl(baseUrl = get(BASE_URL))
        }
    }
}

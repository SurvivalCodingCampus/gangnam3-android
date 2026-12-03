package com.suwonsmartapp.recipeapp.core.di

import com.suwonsmartapp.recipeapp.data.repository.BookmarkRepositoryImpl
import com.suwonsmartapp.recipeapp.data.repository.FakeRecipeRepository
import com.suwonsmartapp.recipeapp.domain.repository.BookmarkRepository
import com.suwonsmartapp.recipeapp.domain.repository.RecipeRepository
import org.koin.dsl.module

val repositoryTestModule = module {
    single<RecipeRepository> { FakeRecipeRepository() }
    single<BookmarkRepository> { BookmarkRepositoryImpl() }
}

val repositoryModule = module {
    single<RecipeRepository> { FakeRecipeRepository() }
    single<BookmarkRepository> { BookmarkRepositoryImpl() }
}
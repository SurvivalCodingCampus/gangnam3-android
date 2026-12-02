package com.suwonsmartapp.recipeapp.core.di

import com.suwonsmartapp.recipeapp.data.repository.FakeRecipeRepository
import com.suwonsmartapp.recipeapp.domain.repository.RecipeRepository
import org.koin.dsl.module

val repositoryTestModule = module {
    single<RecipeRepository> { FakeRecipeRepository() }
}

val repositoryModule = module {
    single<RecipeRepository> { FakeRecipeRepository() }
}
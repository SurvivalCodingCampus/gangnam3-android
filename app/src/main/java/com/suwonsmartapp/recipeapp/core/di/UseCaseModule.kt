package com.suwonsmartapp.recipeapp.core.di

import com.suwonsmartapp.recipeapp.domain.use_case.GetSavedRecipesUseCase
import org.koin.dsl.module

val useCaseModule = module {
    single { GetSavedRecipesUseCase(get()) }
}
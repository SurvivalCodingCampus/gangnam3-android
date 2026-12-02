package com.suwonsmartapp.recipeapp.core.di

import com.suwonsmartapp.recipeapp.recipe.domain.usecases.GetRecipeDetailsUseCase
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.GetRecipeUseCase
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.GetSavedRecipesUseCase
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.ToggleBookmarkUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val useCaseModule = module {
    factoryOf(::GetRecipeUseCase)
    factoryOf(::GetRecipeDetailsUseCase)
    factoryOf(::GetSavedRecipesUseCase)
    factoryOf(::ToggleBookmarkUseCase)
}

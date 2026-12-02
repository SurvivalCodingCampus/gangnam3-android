package com.suwonsmartapp.recipeapp.core.di

import com.suwonsmartapp.recipeapp.recipe.domain.usecases.GetRecipeDetailsUseCase
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.GetRecipeUseCase
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.GetSavedRecipesUseCase
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.ToggleBookmarkUseCase
import org.koin.dsl.module

val useCaseModule = module {
    factory { GetRecipeUseCase(recipeRepository = get()) }
    factory { GetRecipeDetailsUseCase(getRecipeUseCase = get(), procedureRepository = get()) }
    factory { GetSavedRecipesUseCase(recipeRepository = get(), bookmarkRepository = get()) }
    factory { ToggleBookmarkUseCase(bookmarkRepository = get()) }
}

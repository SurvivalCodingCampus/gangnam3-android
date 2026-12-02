package com.suwonsmartapp.recipeapp.core.di

import com.suwonsmartapp.recipeapp.presentation.saved_recipes.SavedRecipesViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val viewModelModule = module {
//    viewModel { SavedRecipesViewModel(get()) }

    viewModelOf(::SavedRecipesViewModel)
}

package com.suwonsmartapp.recipeapp.core.di

import com.suwonsmartapp.recipeapp.auth.presentation.sign_in.SignInScreenViewModel
import com.suwonsmartapp.recipeapp.auth.presentation.splash.SplashScreenViewModel
import com.suwonsmartapp.recipeapp.recipe.presentation.home.HomeScreenViewModel
import com.suwonsmartapp.recipeapp.recipe.presentation.recipe_detail.RecipeDetailScreenViewModel
import com.suwonsmartapp.recipeapp.recipe.presentation.saved_recipes.SavedRecipesScreenViewModel
import com.suwonsmartapp.recipeapp.recipe.presentation.search_recipes.SearchRecipesScreenViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val viewModelModule = module {
    viewModelOf(::SplashScreenViewModel)
    viewModelOf(::SignInScreenViewModel)
    viewModelOf(::HomeScreenViewModel)
    viewModelOf(::SearchRecipesScreenViewModel)
    viewModelOf(::SavedRecipesScreenViewModel)
    // recipeId는 화면에서 parametersOf(recipeId)로 넘겨받음
    viewModelOf(::RecipeDetailScreenViewModel)
}

package com.example.gangnam3.core.di

import com.example.gangnam3.data.datasource.MockRecipeDataSource
import com.example.gangnam3.data.datasource.RecipeDataSource
import com.example.gangnam3.data.repository.BookmarkRepositoryImpl
import com.example.gangnam3.data.repository.IngredientRepositoryImpl
import com.example.gangnam3.data.repository.ProcedureRepositoryImpl
import com.example.gangnam3.data.repository.RecipeRepositoryImpl
import com.example.gangnam3.domain.repository.BookmarkRepository
import com.example.gangnam3.domain.repository.IngredientRepository
import com.example.gangnam3.domain.repository.ProcedureRepository
import com.example.gangnam3.domain.repository.RecipeRepository
import com.example.gangnam3.domain.use_case.GetRecipeDetailsUseCase
import com.example.gangnam3.domain.use_case.GetSavedRecipesUseCase
import com.example.gangnam3.domain.use_case.ToggleBookmarkUseCase
import com.example.gangnam3.presentation.home.HomeViewModel
import com.example.gangnam3.presentation.recipe_details.RecipeDetailsViewModel
import com.example.gangnam3.presentation.savedrecipes.SavedRecipesViewModel
import com.example.gangnam3.presentation.search_recipes.SearchRecipesViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import android.app.Application
import com.example.gangnam3.core.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class RecipeApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@RecipeApplication)
            modules(appModules)
        }
    }
}
val dataModule = module {
    single<RecipeDataSource> { MockRecipeDataSource() }
    single<RecipeRepository> { RecipeRepositoryImpl(get()) }
    single<BookmarkRepository> { BookmarkRepositoryImpl() }
    single<IngredientRepository> { IngredientRepositoryImpl() }
    single<ProcedureRepository> { ProcedureRepositoryImpl() }
}

val domainModule = module {
    single { GetSavedRecipesUseCase(get(), get()) }
    single { ToggleBookmarkUseCase(get()) }
    single { GetRecipeDetailsUseCase(get(), get(), get()) }
}

val presentationModule = module {
    viewModelOf(::HomeViewModel)
    viewModelOf(::SavedRecipesViewModel)
    viewModelOf(::SearchRecipesViewModel)
    viewModel { (recipeId: Int) ->
        RecipeDetailsViewModel(
            recipeId = recipeId,
            getRecipeDetailsUseCase = get()
        )
    }
}

val appModules = listOf(dataModule, domainModule, presentationModule)
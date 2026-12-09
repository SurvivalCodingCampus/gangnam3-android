package com.suwonsmartapp.recipeapp.recipe.di

import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeIngredientDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeProcedureDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeRecipeDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.IngredientDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.ProcedureDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.RecipeDataSource
import com.suwonsmartapp.recipeapp.recipe.data.repositories.OfflineFirstBookmarkRepository
import com.suwonsmartapp.recipeapp.recipe.data.repositories.RemoteIngredientRepository
import com.suwonsmartapp.recipeapp.recipe.data.repositories.RemoteProcedureRepository
import com.suwonsmartapp.recipeapp.recipe.data.repositories.RemoteRecipeRepository
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.BookmarkRepository
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.IngredientRepository
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.ProcedureRepository
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.RecipeRepository
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.GetRecipeDetailsUseCase
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.GetRecipeUseCase
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.GetSavedRecipesUseCase
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.ToggleBookmarkUseCase
import com.suwonsmartapp.recipeapp.recipe.presentation.home.HomeViewModel
import com.suwonsmartapp.recipeapp.recipe.presentation.recipe_detail.RecipeDetailViewModel
import com.suwonsmartapp.recipeapp.recipe.presentation.saved_recipes.SavedRecipesViewModel
import com.suwonsmartapp.recipeapp.recipe.presentation.search_recipes.SearchRecipesViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

// domain 패키지는 순수 Kotlin으로 두려고 Koin 모듈은 기능 단위 di 패키지에 모음
val recipeDataModule = module {
    // Fake는 생성자 기본값(statusCode, json)을 써야 해서 람다로 직접 생성
    // 북마크 서버(BookmarkDataSource)는 flavor마다 다름 -> 각 소스셋의 BookmarkModule.kt 참고
    single<RecipeDataSource> { FakeRecipeDataSource() }
    single<IngredientDataSource> { FakeIngredientDataSource() }
    single<ProcedureDataSource> { FakeProcedureDataSource() }

    singleOf(::RemoteRecipeRepository) bind RecipeRepository::class
    singleOf(::RemoteIngredientRepository) bind IngredientRepository::class
    singleOf(::RemoteProcedureRepository) bind ProcedureRepository::class
    // Offline-first 북마크: Room(coreDataModule) + 서버(BookmarkModule) + WorkManager 동기화
    singleOf(::OfflineFirstBookmarkRepository) bind BookmarkRepository::class
}

// 상태가 없는 UseCase는 싱글턴
val recipeDomainModule = module {
    singleOf(::GetRecipeUseCase)
    singleOf(::GetRecipeDetailsUseCase)
    singleOf(::GetSavedRecipesUseCase)
    singleOf(::ToggleBookmarkUseCase)
}

val recipePresentationModule = module {
    viewModelOf(::HomeViewModel)
    viewModelOf(::SearchRecipesViewModel)
    viewModelOf(::SavedRecipesViewModel)
    // recipeId는 화면에서 parametersOf(recipeId)로 넘겨받음
    viewModelOf(::RecipeDetailViewModel)
}

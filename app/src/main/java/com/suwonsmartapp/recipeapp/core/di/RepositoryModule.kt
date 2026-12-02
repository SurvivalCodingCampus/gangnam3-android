package com.suwonsmartapp.recipeapp.core.di

import com.suwonsmartapp.recipeapp.auth.data.datasources.AuthDataSource
import com.suwonsmartapp.recipeapp.auth.data.datasources.FakeAuthDataSource
import com.suwonsmartapp.recipeapp.auth.data.repositories.AuthRepositoryImpl
import com.suwonsmartapp.recipeapp.auth.domain.repositories.AuthRepository
import com.suwonsmartapp.recipeapp.profile.data.datasources.FakeUserDataSource
import com.suwonsmartapp.recipeapp.profile.data.datasources.UserDataSource
import com.suwonsmartapp.recipeapp.profile.data.repositories.UserRepositoryImpl
import com.suwonsmartapp.recipeapp.profile.domain.repositories.UserRepository
import com.suwonsmartapp.recipeapp.recipe.data.datasources.BookmarkDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeBookmarkDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeIngredientDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeProcedureDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeRecipeDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.IngredientDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.ProcedureDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.RecipeDataSource
import com.suwonsmartapp.recipeapp.recipe.data.repositories.BookmarkRepositoryImpl
import com.suwonsmartapp.recipeapp.recipe.data.repositories.IngredientRepositoryImpl
import com.suwonsmartapp.recipeapp.recipe.data.repositories.ProcedureRepositoryImpl
import com.suwonsmartapp.recipeapp.recipe.data.repositories.RecipeRepositoryImpl
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.BookmarkRepository
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.IngredientRepository
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.ProcedureRepository
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.RecipeRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val repositoryModule = module {
    // bind 인터페이스 이름으로도 찾을 수 있게 해줌
    singleOf(::FakeRecipeDataSource) bind RecipeDataSource::class
    singleOf(::FakeBookmarkDataSource) bind BookmarkDataSource::class
    singleOf(::FakeIngredientDataSource) bind IngredientDataSource::class
    singleOf(::FakeProcedureDataSource) bind ProcedureDataSource::class
    singleOf(::FakeUserDataSource) bind UserDataSource::class
    singleOf(::FakeAuthDataSource) bind AuthDataSource::class

    singleOf(::RecipeRepositoryImpl) bind RecipeRepository::class
    singleOf(::BookmarkRepositoryImpl) bind BookmarkRepository::class
    singleOf(::IngredientRepositoryImpl) bind IngredientRepository::class
    singleOf(::ProcedureRepositoryImpl) bind ProcedureRepository::class
    singleOf(::UserRepositoryImpl) bind UserRepository::class
    singleOf(::AuthRepositoryImpl) bind AuthRepository::class
}

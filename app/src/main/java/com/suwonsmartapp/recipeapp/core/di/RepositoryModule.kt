package com.suwonsmartapp.recipeapp.core.di

import com.suwonsmartapp.recipeapp.auth.data.repositories.AuthRepositoryImpl
import com.suwonsmartapp.recipeapp.auth.domain.repositories.AuthRepository
import com.suwonsmartapp.recipeapp.profile.data.repositories.UserRepositoryImpl
import com.suwonsmartapp.recipeapp.profile.domain.repositories.UserRepository
import com.suwonsmartapp.recipeapp.recipe.data.repositories.BookmarkRepositoryImpl
import com.suwonsmartapp.recipeapp.recipe.data.repositories.IngredientRepositoryImpl
import com.suwonsmartapp.recipeapp.recipe.data.repositories.ProcedureRepositoryImpl
import com.suwonsmartapp.recipeapp.recipe.data.repositories.RecipeRepositoryImpl
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.BookmarkRepository
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.IngredientRepository
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.ProcedureRepository
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.RecipeRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// 인터페이스(RecipeRepository)를 달라고 하면 구현체(RecipeRepositoryImpl)를 주도록 연결
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindRecipeRepository(impl: RecipeRepositoryImpl): RecipeRepository

    @Binds
    @Singleton
    abstract fun bindBookmarkRepository(impl: BookmarkRepositoryImpl): BookmarkRepository

    @Binds
    @Singleton
    abstract fun bindIngredientRepository(impl: IngredientRepositoryImpl): IngredientRepository

    @Binds
    @Singleton
    abstract fun bindProcedureRepository(impl: ProcedureRepositoryImpl): ProcedureRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository
}

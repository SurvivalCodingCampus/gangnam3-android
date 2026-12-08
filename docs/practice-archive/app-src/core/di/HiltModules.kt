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
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryBindModule {

    @Binds
    @Singleton
    abstract fun bindRecipeRepository(
        impl: RecipeRepositoryImpl
    ): RecipeRepository

    @Binds
    @Singleton
    abstract fun bindBookmarkRepository(
        impl: BookmarkRepositoryImpl
    ): BookmarkRepository

    @Binds
    @Singleton
    abstract fun bindIngredientRepository(
        impl: IngredientRepositoryImpl
    ): IngredientRepository

    @Binds
    @Singleton
    abstract fun bindProcedureRepository(
        impl: ProcedureRepositoryImpl
    ): ProcedureRepository
}

@Module
@InstallIn(SingletonComponent::class)
object DataSourceProvideModule {

    @Provides
    @Singleton
    fun provideRecipeDataSource(): RecipeDataSource = MockRecipeDataSource()
}
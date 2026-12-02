package com.suwonsmartapp.recipeapp.core.di

import com.suwonsmartapp.recipeapp.auth.data.datasources.AuthDataSource
import com.suwonsmartapp.recipeapp.auth.data.datasources.FakeAuthDataSource
import com.suwonsmartapp.recipeapp.profile.data.datasources.FakeUserDataSource
import com.suwonsmartapp.recipeapp.profile.data.datasources.UserDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.BookmarkDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeBookmarkDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeIngredientDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeProcedureDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeRecipeDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.IngredientDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.ProcedureDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.RecipeDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// Fake DataSource는 생성자에 기본값 파라미터가 있어서 @Inject 대신 직접 만들어서 제공
@Module
@InstallIn(SingletonComponent::class)
object DataSourceModule {
    @Provides
    @Singleton
    fun provideRecipeDataSource(): RecipeDataSource = FakeRecipeDataSource()

    @Provides
    @Singleton
    fun provideBookmarkDataSource(): BookmarkDataSource = FakeBookmarkDataSource()

    @Provides
    @Singleton
    fun provideIngredientDataSource(): IngredientDataSource = FakeIngredientDataSource()

    @Provides
    @Singleton
    fun provideProcedureDataSource(): ProcedureDataSource = FakeProcedureDataSource()

    @Provides
    @Singleton
    fun provideUserDataSource(): UserDataSource = FakeUserDataSource()

    @Provides
    @Singleton
    fun provideAuthDataSource(): AuthDataSource = FakeAuthDataSource()
}

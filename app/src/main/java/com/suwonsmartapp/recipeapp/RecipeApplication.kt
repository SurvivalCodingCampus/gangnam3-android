package com.suwonsmartapp.recipeapp

import android.app.Application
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
import com.suwonsmartapp.recipeapp.recipe.data.datasources.IngredientDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.ProcedureDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeRecipeDataSource
import com.suwonsmartapp.recipeapp.recipe.data.datasources.RecipeDataSource
import com.suwonsmartapp.recipeapp.recipe.data.repositories.BookmarkRepositoryImpl
import com.suwonsmartapp.recipeapp.recipe.data.repositories.IngredientRepositoryImpl
import com.suwonsmartapp.recipeapp.recipe.data.repositories.ProcedureRepositoryImpl
import com.suwonsmartapp.recipeapp.recipe.data.repositories.RecipeRepositoryImpl
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.BookmarkRepository
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.IngredientRepository
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.ProcedureRepository
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.RecipeRepository

class RecipeApplication : Application() {
    val recipeDataSource: RecipeDataSource by lazy {
        FakeRecipeDataSource()
    }

    val recipeRepository: RecipeRepository by lazy {
        RecipeRepositoryImpl(recipeDataSource)
    }

    val bookmarkDataSource: BookmarkDataSource by lazy {
        FakeBookmarkDataSource()
    }

    val bookmarkRepository: BookmarkRepository by lazy {
        BookmarkRepositoryImpl(bookmarkDataSource)
    }

    val ingredientDataSource: IngredientDataSource by lazy {
        FakeIngredientDataSource()
    }

    val ingredientRepository: IngredientRepository by lazy {
        IngredientRepositoryImpl(ingredientDataSource)
    }

    val procedureDataSource: ProcedureDataSource by lazy {
        FakeProcedureDataSource()
    }

    val procedureRepository: ProcedureRepository by lazy {
        ProcedureRepositoryImpl(procedureDataSource)
    }

    val userDataSource: UserDataSource by lazy {
        FakeUserDataSource()
    }

    val userRepository: UserRepository by lazy {
        UserRepositoryImpl(userDataSource)
    }

    val authDataSource: AuthDataSource by lazy {
        FakeAuthDataSource()
    }

    val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(authDataSource)
    }

    override fun onCreate() {
        super.onCreate()

        // 의존성 주입하는 부분
    }
}

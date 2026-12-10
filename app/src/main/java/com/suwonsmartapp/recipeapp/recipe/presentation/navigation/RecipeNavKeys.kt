package com.suwonsmartapp.recipeapp.recipe.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object HomeKey : NavKey

@Serializable
data object SavedRecipesKey : NavKey

@Serializable
data object SearchRecipesKey : NavKey

// 레시피 객체 대신 id만 넘기고, 상세 화면 ViewModel이 직접 불러옴
@Serializable
data class RecipeDetailKey(val recipeId: Long) : NavKey

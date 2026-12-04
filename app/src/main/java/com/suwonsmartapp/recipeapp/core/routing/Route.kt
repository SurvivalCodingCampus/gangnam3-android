package com.suwonsmartapp.recipeapp.core.routing

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface Route : NavKey {
    @Serializable
    data class RecipeDetail(val recipeId: String) : Route

    @Serializable
    data object Splash : Route

    @Serializable
    data object SignIn : Route

    @Serializable
    data object SignUp : Route

    @Serializable
    data object Main : Route

    @Serializable
    data object Home : Route

    @Serializable
    data class Ingredients(val recipeId: String) : Route

    @Serializable
    data object SavedRecipes : Route

    @Serializable
    data object Notification : Route

    @Serializable
    data object Profile : Route
}

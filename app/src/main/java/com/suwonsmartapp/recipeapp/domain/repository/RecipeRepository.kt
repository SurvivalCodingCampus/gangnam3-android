package com.suwonsmartapp.recipeapp.domain.repository

import com.suwonsmartapp.recipeapp.domain.model.Recipe

interface RecipeRepository {
    suspend fun getRecipes(): List<Recipe>
    suspend fun getRecipe(id: String): Recipe?
}
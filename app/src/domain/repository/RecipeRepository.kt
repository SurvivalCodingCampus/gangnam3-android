package com.example.gangnam3.domain.repository

import com.example.gangnam3.domain.model.Recipe

interface RecipeRepository {
    suspend fun getRecipes(): List<Recipe>
    suspend fun getRecipesByIds(ids: List<Int>): List<Recipe>
    suspend fun getRecipeById(id: Int): Recipe?
}
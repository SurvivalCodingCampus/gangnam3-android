package com.example.gangnam3.domain.repository

import com.example.gangnam3.domain.model.Ingredient

interface IngredientRepository {
    suspend fun getIngredientsByRecipeId(recipeId: Int): List<Ingredient>
}
package com.example.gangnam3.data.repository

import com.example.gangnam3.domain.model.Ingredient
import com.example.gangnam3.domain.repository.IngredientRepository

class IngredientRepositoryImpl : IngredientRepository {
    override suspend fun getIngredientsByRecipeId(recipeId: Int): List<Ingredient> {
        return listOf(
            Ingredient(id = 1, name = "Tomatoes", amount = "500g"),
            Ingredient(id = 2, name = "Cabbage", amount = "300g"),
            Ingredient(id = 3, name = "Taco", amount = "300g"),
            Ingredient(id = 4, name = "Slice Bread", amount = "300g")
        )
    }
}

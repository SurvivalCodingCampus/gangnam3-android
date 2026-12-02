package com.suwonsmartapp.recipeapp.recipe.data.models

import kotlinx.serialization.Serializable

@Serializable
data class RecipeIngredientDto(
    val ingredient: IngredientDto? = null,
    val amount: Int? = null,
)

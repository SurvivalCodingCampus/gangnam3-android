package com.suwonsmartapp.recipeapp.recipe.data.models

import kotlinx.serialization.Serializable

@Serializable
data class IngredientsResponseDto(
    val ingredients: List<IngredientDto> = listOf(),
)

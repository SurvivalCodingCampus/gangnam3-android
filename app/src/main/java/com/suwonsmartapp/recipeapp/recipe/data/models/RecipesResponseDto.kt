package com.suwonsmartapp.recipeapp.recipe.data.models

import kotlinx.serialization.Serializable

@Serializable
data class RecipesResponseDto(
    val recipes: List<RecipeDto> = listOf(),
)

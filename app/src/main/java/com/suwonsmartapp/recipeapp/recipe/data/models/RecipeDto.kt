package com.suwonsmartapp.recipeapp.recipe.data.models

import kotlinx.serialization.Serializable

@Serializable
data class RecipeDto(
    val id: Long? = null,
    val category: String? = null,
    val name: String? = null,
    val image: String? = null,
    val chef: String? = null,
    val time: String? = null,
    val rating: Double? = null,
    val ingredients: List<RecipeIngredientDto> = listOf(),
    val reviewCount: Int? = null,
    val serve: Int? = null,
    val chefImage: String? = null,
    val chefLocation: String? = null,
)

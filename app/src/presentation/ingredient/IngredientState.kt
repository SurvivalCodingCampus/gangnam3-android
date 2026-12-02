package com.example.gangnam3.presentation.ingredient

import com.example.gangnam3.domain.model.Ingredient
import com.example.gangnam3.domain.model.Recipe

data class IngredientState(
    val recipe: Recipe? = null,
    val ingredients: List<Ingredient> = emptyList(),
    val servingCount: Int = 1,
    val itemCountText: String = "10 Items",
    val reviewSummary: String = "(13k Reviews)",
    val location: String = "Lagos, Nigeria",
    val isFollowing: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
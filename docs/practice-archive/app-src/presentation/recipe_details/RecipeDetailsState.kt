package com.example.gangnam3.presentation.recipe_details

import com.example.gangnam3.domain.model.Ingredient
import com.example.gangnam3.domain.model.ProcedureStep
import com.example.gangnam3.domain.model.Recipe

enum class RecipeDetailTab {
    INGREDIENT,
    PROCEDURE
}

data class RecipeDetailsState(
    val recipe: Recipe? = null,
    val ingredients: List<Ingredient> = emptyList(),
    val procedures: List<ProcedureStep> = emptyList(),
    val selectedTab: RecipeDetailTab = RecipeDetailTab.INGREDIENT,
    val servingCount: Int = 1,
    val totalItemsCount: Int = 10,
    val totalStepsCount: Int = 10,
    val reviewSummary: String = "(13k Reviews)",
    val location: String = "Lagos, Nigeria",
    val isFollowing: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
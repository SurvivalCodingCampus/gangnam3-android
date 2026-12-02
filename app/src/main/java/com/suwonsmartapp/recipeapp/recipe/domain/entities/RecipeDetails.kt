package com.suwonsmartapp.recipeapp.recipe.domain.entities

// 상세 화면에 필요한 것: 레시피 + 재료 + 조리 순서
data class RecipeDetails(
    val recipe: Recipe,
    val ingredients: List<RecipeIngredient>,
    val procedures: List<Procedure>,
)

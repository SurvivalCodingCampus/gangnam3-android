package com.example.gangnam3.domain.model

data class RecipeDetails(
    val recipe: Recipe,
    val ingredients: List<Ingredient>,
    val procedures: List<ProcedureStep>
)

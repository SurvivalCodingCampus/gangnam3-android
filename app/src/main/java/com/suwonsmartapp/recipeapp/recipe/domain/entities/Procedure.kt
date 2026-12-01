package com.suwonsmartapp.recipeapp.recipe.domain.entities

// 레시피 조리 순서 한 단계
data class Procedure(
    val recipeId: Long,
    val step: Int,
    val content: String,
)

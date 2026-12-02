package com.suwonsmartapp.recipeapp.recipe.data.datasources

import com.suwonsmartapp.recipeapp.core.network.Response
import com.suwonsmartapp.recipeapp.recipe.data.models.IngredientsResponseDto

interface IngredientDataSource {
    // GET /ingredients → 전체 재료 목록
    suspend fun getIngredients(): Response<IngredientsResponseDto>
}

package com.suwonsmartapp.recipeapp.recipe.domain.repositories

import com.suwonsmartapp.recipeapp.core.network.NetworkError
import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Ingredient

interface IngredientRepository {
    // 전체 재료 목록 (이름, 이미지 원본)
    suspend fun getIngredients(): Result<List<Ingredient>, NetworkError>
}

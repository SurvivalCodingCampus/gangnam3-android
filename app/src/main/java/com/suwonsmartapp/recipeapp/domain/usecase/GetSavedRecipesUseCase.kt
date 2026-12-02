package com.suwonsmartapp.recipeapp.domain.usecase

import com.suwonsmartapp.recipeapp.data.repository.RecipeRepository

// 저장한 레시피 목록을 가져온다
class GetSavedRecipesUseCase(
    private val recipeRepository: RecipeRepository,
)

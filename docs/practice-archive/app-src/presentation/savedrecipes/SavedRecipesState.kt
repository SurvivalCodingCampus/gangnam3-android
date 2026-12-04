package com.example.gangnam3.presentation.savedrecipes

import com.example.gangnam3.domain.model.Recipe

data class SavedRecipesState(
    val recipes: List<Recipe> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
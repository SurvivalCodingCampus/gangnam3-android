package com.suwonsmartapp.recipeapp.data.repository

import com.suwonsmartapp.recipeapp.data.data_source.RecipeDataSource
import com.suwonsmartapp.recipeapp.data.mapper.toRecipe
import com.suwonsmartapp.recipeapp.domain.model.Recipe
import com.suwonsmartapp.recipeapp.domain.repository.RecipeRepository

class RecipeRepositoryImpl(
    private val recipeDataSource: RecipeDataSource,
) : RecipeRepository {

    override suspend fun getRecipes(): List<Recipe> {
        return recipeDataSource.getRecipes().map { it.toRecipe() }
    }
}

package com.example.gangnam3.data.repository

import com.example.gangnam3.data.datasource.RecipeDataSource
import com.example.gangnam3.domain.model.Recipe
import com.example.gangnam3.domain.repository.RecipeRepository

class RecipeRepositoryImpl(
    private val dataSource: RecipeDataSource
) : RecipeRepository {

    override suspend fun getRecipes(): List<Recipe> {
        return dataSource.fetchRecipes()
    }

    override suspend fun getRecipesByIds(ids: List<Int>): List<Recipe> {
        val idSet = ids.toSet()
        return dataSource.fetchRecipes().filter { it.id in idSet }
    }

    override suspend fun getRecipeById(id: Int): Recipe? {
        return dataSource.fetchRecipes().find { it.id == id }
    }
}
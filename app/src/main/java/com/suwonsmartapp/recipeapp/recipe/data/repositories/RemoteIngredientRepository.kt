package com.suwonsmartapp.recipeapp.recipe.data.repositories

import com.suwonsmartapp.recipeapp.core.domain.DataError
import com.suwonsmartapp.recipeapp.core.domain.Result
import com.suwonsmartapp.recipeapp.core.network.safeCall
import com.suwonsmartapp.recipeapp.recipe.data.datasources.IngredientDataSource
import com.suwonsmartapp.recipeapp.recipe.data.mappers.toModel
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Ingredient
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.IngredientRepository

class RemoteIngredientRepository(
    private val dataSource: IngredientDataSource,
) : IngredientRepository {
    override suspend fun getIngredients(): Result<List<Ingredient>, DataError.Network> = safeCall(
        request = { dataSource.getIngredients() },
        transform = { body -> body.ingredients.map { it.toModel() } },
    )
}

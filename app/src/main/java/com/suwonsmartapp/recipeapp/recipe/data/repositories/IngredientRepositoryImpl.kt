package com.suwonsmartapp.recipeapp.recipe.data.repositories

import com.suwonsmartapp.recipeapp.core.network.NetworkError
import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.core.network.safeCall
import com.suwonsmartapp.recipeapp.recipe.data.datasources.IngredientDataSource
import com.suwonsmartapp.recipeapp.recipe.data.mappers.toModel
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Ingredient
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.IngredientRepository
import javax.inject.Inject

class IngredientRepositoryImpl @Inject constructor(
    private val dataSource: IngredientDataSource,
) : IngredientRepository {
    override suspend fun getIngredients(): Result<List<Ingredient>, NetworkError> = safeCall(
        request = { dataSource.getIngredients() },
        transform = { body -> body.ingredients.map { it.toModel() } },
    )
}

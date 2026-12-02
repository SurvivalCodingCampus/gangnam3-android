package com.suwonsmartapp.recipeapp.recipe.data.mappers

import com.suwonsmartapp.recipeapp.recipe.data.models.IngredientDto
import com.suwonsmartapp.recipeapp.recipe.data.models.RecipeDto
import com.suwonsmartapp.recipeapp.recipe.data.models.RecipeIngredientDto
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Ingredient
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Recipe
import com.suwonsmartapp.recipeapp.recipe.domain.entities.RecipeIngredient

fun IngredientDto.toModel(): Ingredient = Ingredient(
    id = id ?: 0L,
    name = name.orEmpty(),
    image = image.orEmpty(),
)

fun Ingredient.toDto(): IngredientDto = IngredientDto(
    id = id,
    name = name,
    image = image,
)

fun RecipeIngredientDto.toModel(): RecipeIngredient = RecipeIngredient(
    ingredient = (ingredient ?: IngredientDto()).toModel(),
    amount = amount ?: 0,
)

fun RecipeIngredient.toDto(): RecipeIngredientDto = RecipeIngredientDto(
    ingredient = ingredient.toDto(),
    amount = amount,
)

fun RecipeDto.toModel(): Recipe = Recipe(
    id = id ?: 0L,
    category = category.orEmpty(),
    name = name.orEmpty(),
    image = image.orEmpty(),
    chef = chef.orEmpty(),
    time = time.orEmpty(),
    rating = rating ?: 0.0,
    ingredients = ingredients.map { it.toModel() },
    reviewCount = reviewCount ?: 0,
    serve = serve ?: 0,
    chefImage = chefImage.orEmpty(),
    chefLocation = chefLocation.orEmpty(),
)

fun Recipe.toDto(): RecipeDto = RecipeDto(
    id = id,
    category = category,
    name = name,
    image = image,
    chef = chef,
    time = time,
    rating = rating,
    ingredients = ingredients.map { it.toDto() },
    reviewCount = reviewCount,
    serve = serve,
    chefImage = chefImage,
    chefLocation = chefLocation,
)

package com.suwonsmartapp.recipeapp.recipe.data.local

import com.suwonsmartapp.recipeapp.recipe.data.models.RecipeDto

// 서버 DTO -> DB에 넣을 Entity
// isSynced: 서버에서 받아온 거면 true, 기기에서 새로 북마크한 거면 false
fun RecipeDto.toEntity(isSynced: Boolean): SavedRecipeEntity = SavedRecipeEntity(
    id = id ?: 0L,
    category = category.orEmpty(),
    name = name.orEmpty(),
    image = image.orEmpty(),
    chef = chef.orEmpty(),
    time = time.orEmpty(),
    rating = rating ?: 0.0,
    ingredients = ingredients,
    reviewCount = reviewCount ?: 0,
    serve = serve ?: 0,
    chefImage = chefImage.orEmpty(),
    chefLocation = chefLocation.orEmpty(),
    isSynced = isSynced,
)

// DB Entity -> DTO
fun SavedRecipeEntity.toDto(): RecipeDto = RecipeDto(
    id = id,
    category = category,
    name = name,
    image = image,
    chef = chef,
    time = time,
    rating = rating,
    ingredients = ingredients,
    reviewCount = reviewCount,
    serve = serve,
    chefImage = chefImage,
    chefLocation = chefLocation,
)

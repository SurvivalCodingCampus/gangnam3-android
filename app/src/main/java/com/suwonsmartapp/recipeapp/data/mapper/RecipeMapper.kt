package com.suwonsmartapp.recipeapp.data.mapper

import com.suwonsmartapp.recipeapp.data.data_source.RecipeDto
import com.suwonsmartapp.recipeapp.domain.model.Recipe
import com.suwonsmartapp.recipeapp.domain.model.RecipeCategory
import com.suwonsmartapp.recipeapp.domain.model.UserSummary

// RecipeDto(JSON 모양) -> Recipe(앱에서 쓰는 모델)
// mock JSON 에 없는 값(videoUrl, reviewCount, createAt 등)은 기본값으로 채운다
fun RecipeDto.toRecipe(): Recipe {
    val chefName = chef.orEmpty() //orEmpty는 null을 ""로 반환

    return Recipe(
        id = id?.toString().orEmpty(),
        title = name.orEmpty(),
        imageUrl = image.orEmpty(),
        videoUrl = "",
        chef = UserSummary(
            id = chefName,
            name = chefName,
            profileImageUrl = "",
            location = "",
        ),
        category = RecipeCategory.entries
            .find { it.name.equals(category, ignoreCase = true) }
            ?: RecipeCategory.UNKNOWN,
        reviewCount = 0,
        // "20 min" -> 20
        cookingTimeMinutes = time.orEmpty().filter { it.isDigit() }.toIntOrNull() ?: 0,
        createAt = 0L,
        rating = rating ?: 0.0,
    )
}

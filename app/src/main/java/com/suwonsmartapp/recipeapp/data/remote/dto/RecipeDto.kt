package com.suwonsmartapp.recipeapp.data.remote.dto

import com.suwonsmartapp.recipeapp.domain.model.Ingredient
import com.suwonsmartapp.recipeapp.domain.model.Recipe
import com.suwonsmartapp.recipeapp.domain.model.RecipeCategory
import com.suwonsmartapp.recipeapp.domain.model.UserSummary
import kotlinx.serialization.Serializable

@Serializable
data class RecipesResponseDto(
    val recipes: List<RecipeDto> = emptyList(),
)

@Serializable
data class RecipeDto(
    val id: Int,
    val category: String = "",
    val name: String = "",
    val image: String = "",
    val chef: String = "",
    val time: String = "",
    val rating: Double = 0.0,
    val ingredients: List<RecipeIngredientDto> = emptyList(),
)

@Serializable
data class RecipeIngredientDto(
    val ingredient: IngredientDto,
    val amount: Int = 0,
)

@Serializable
data class IngredientDto(
    val id: Int,
    val name: String = "",
    val image: String = "",
)

/**
 * 서버의 [RecipeDto]를 도메인 모델 [Recipe]로 변환합니다.
 */
fun RecipeDto.toDomain(): Recipe {
    val parsedCategory = RecipeCategory.entries.firstOrNull {
        it.name.equals(category, ignoreCase = true)
    } ?: RecipeCategory.UNKNOWN

    val parsedMinutes = time
        .removeSuffix("min")
        .trim()
        .toIntOrNull() ?: 0

    return Recipe(
        id = id.toString(),
        title = name,
        imageUrl = image,
        videoUrl = "",
        chef = UserSummary(
            id = "",
            name = chef,
            profileImageUrl = "",
            location = "",
        ),
        category = parsedCategory,
        reviewCount = 0,
        cookingTimeMinutes = parsedMinutes,
        createAt = 0L,
        rating = rating,
        ingredients = ingredients.map { it.toDomain() },
    )
}

fun RecipeIngredientDto.toDomain(): Ingredient = Ingredient(
    name = ingredient.name,
    imageUrl = ingredient.image,
    grams = amount,
    description = ingredient.name,
)

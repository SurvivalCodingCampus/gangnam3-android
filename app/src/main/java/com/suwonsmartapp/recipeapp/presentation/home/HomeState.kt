package com.suwonsmartapp.recipeapp.presentation.home

import com.suwonsmartapp.recipeapp.domain.model.Recipe
import com.suwonsmartapp.recipeapp.domain.model.RecipeCategory as DataRecipeCategory

data class HomeState(
    val userName: String = "Jega",
    val selectedCategory: RecipeCategory = RecipeCategory.All,
    val recipes: List<Recipe> = emptyList(),
    val bookmarkedIds: Set<String> = emptySet(),
) {
    val filteredRecipes: List<Recipe>
        get() = when (val category = selectedCategory) {
            RecipeCategory.All -> recipes
            is RecipeCategory.Cuisine -> recipes.filter { it.category == category.dataCategory }
        }

    // New Recipes : 최근에 등록한 순서 (카테고리 필터와 무관)
    val newRecipes: List<Recipe>
        get() = recipes.sortedByDescending { it.createAt }
}

// 홈 화면의 카테고리 탭
// - All : 필터 없음 (데이터를 갖지 않는 단일 객체)
// - Cuisine : 데이터 계층의 카테고리 하나에 대응 (하위 타입마다 다른 데이터를 가질 수 있다)
sealed class RecipeCategory {
    data object All : RecipeCategory()

    sealed class Cuisine(val dataCategory: DataRecipeCategory) : RecipeCategory()

    data object Indian : Cuisine(DataRecipeCategory.INDIAN)
    data object Italian : Cuisine(DataRecipeCategory.ITALIAN)
    data object Asian : Cuisine(DataRecipeCategory.ASIAN)
    data object Chinese : Cuisine(DataRecipeCategory.CHINESE)

    companion object {
        // enum 의 entries 와 달리 sealed class 는 목록을 직접 정의해야 한다
        // (접근 시점에 생성되도록 lazy 로 둔다)
        val entries: List<RecipeCategory> by lazy {
            listOf(All, Indian, Italian, Asian, Chinese)
        }
    }
}

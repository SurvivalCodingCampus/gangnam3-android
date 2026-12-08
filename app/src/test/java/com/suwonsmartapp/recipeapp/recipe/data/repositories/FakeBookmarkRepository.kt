package com.suwonsmartapp.recipeapp.recipe.data.repositories

import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.recipe.data.datasources.FakeRecipeDataSource
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Recipe
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.BookmarkRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.runBlocking

// 단위 테스트용 가짜 북마크 저장소 (Room은 기기에서만 돌아서 JVM 테스트에서는 이걸 씀)
// MutableStateFlow가 Room 역할 -> 값이 바뀌면 구독 중인 곳에 새 목록이 감
class FakeBookmarkRepository(
    initialRecipes: List<Recipe> = emptyList(),
    // true면 목록 Flow가 에러를 냄 (에러 화면 테스트용)
    private val isBroken: Boolean = false,
) : BookmarkRepository {
    private val savedRecipes = MutableStateFlow(initialRecipes)

    override fun getBookmarkedRecipes(category: String?): Flow<List<Recipe>> {
        if (isBroken) return flow { throw IllegalStateException("DB 오류") }

        return savedRecipes.map { recipes ->
            if (category == null) recipes else recipes.filter { it.category.equals(category, ignoreCase = true) }
        }
    }

    override suspend fun getBookmarkIds(): Set<Long> = savedRecipes.value.map { it.id }.toSet()

    override suspend fun addBookmark(recipe: Recipe) {
        savedRecipes.update { recipes -> recipes.filterNot { it.id == recipe.id } + recipe }
    }

    override suspend fun removeBookmark(recipeId: Long) {
        savedRecipes.update { recipes -> recipes.filterNot { it.id == recipeId } }
    }
}

// FakeRecipeDataSource의 레시피 중 원하는 id만 골라서 만들어줌 (테스트 준비용)
fun testRecipes(vararg ids: Long): List<Recipe> = runBlocking {
    val all = (RecipeRepositoryImpl(FakeRecipeDataSource()).getRecipes() as Result.Success).value
    ids.map { id -> all.first { it.id == id } }
}

package com.example.gangnam3.core.routing

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface Route : NavKey {

    @Serializable
    data object Splash : Route

    @Serializable
    data object SignIn : Route

    @Serializable
    data object SignUp : Route

    @Serializable
    data object Main : Route

    // MainScreen 내부 4개 탭 라우트
    @Serializable
    data object Home : Route

    @Serializable
    data object SavedRecipes : Route

    @Serializable
    data object Notifications : Route

    @Serializable
    data object Profile : Route

    // 저장된 레시피 → 재료 화면
    @Serializable
    data class RecipeIngredient(val recipeId: Int) : Route
}

/*
 * 연결 예시 (NavigationRoot.kt / SavedRecipesScreen에 적용)
 *
 * // SavedRecipesScreen 아이템 클릭 시 (push)
 * onRecipeClick = { recipeId ->
 *     backStack.add(Route.RecipeIngredient(recipeId))
 * }
 *
 * // NavigationRoot.kt entryProvider 내부
 * entry<Route.RecipeIngredient> { key ->
 *     IngredientRoot(
 *         recipeId = key.recipeId,
 *         getRecipeWithIngredientsUseCase = getRecipeWithIngredientsUseCase,
 *         onBackClick = {
 *             if (backStack.size > 1) {
 *                 backStack.removeAt(backStack.lastIndex)
 *             }
 *         },
 *         onProcedureTabClick = { id ->
 *             // 연습문제 3의 Procedure 화면 연결 시 활용
 *         }
 *     )
 * }
 */

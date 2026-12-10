package com.suwonsmartapp.recipeapp.core.routing

import android.net.Uri

sealed interface DeepLink {
    data object SavedRecipes : DeepLink
    data class RecipeDetail(val recipeId: Long) : DeepLink
}

// 딥링크 / 앱 링크를 같은 목적지로 해석
// myapp://recipes/saved              , https://{host}/recipes/saved       -> SavedRecipes
// myapp://recipes/detail/{recipe_id} , https://{host}/recipes/{recipe_id} -> RecipeDetail
// 앱 링크 host는 매니페스트 intent-filter가 이미 걸러주므로 여기선 보지 않음
fun Uri.toDeepLink(): DeepLink? {
    val segments = when {
        scheme == "myapp" && host == "recipes" -> pathSegments
        scheme == "https" && pathSegments.firstOrNull() == "recipes" -> pathSegments.drop(1)
        else -> return null
    }

    return when {
        segments == listOf("saved") -> DeepLink.SavedRecipes
        scheme == "myapp" && segments.size == 2 && segments[0] == "detail" ->
            segments[1].toLongOrNull()?.let(DeepLink::RecipeDetail)
        scheme == "https" && segments.size == 1 ->
            segments[0].toLongOrNull()?.let(DeepLink::RecipeDetail)
        else -> null
    }
}

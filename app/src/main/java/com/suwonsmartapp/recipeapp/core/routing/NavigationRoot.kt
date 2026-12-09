package com.suwonsmartapp.recipeapp.core.routing

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.suwonsmartapp.recipeapp.auth.presentation.sign_in.SignInScreenRoot
import com.suwonsmartapp.recipeapp.auth.presentation.sign_up.SignUpScreenRoot
import com.suwonsmartapp.recipeapp.auth.presentation.splash.SplashScreenRoot
import com.suwonsmartapp.recipeapp.core.extension.clearAndNavigate
import com.suwonsmartapp.recipeapp.core.extension.replace
import com.suwonsmartapp.recipeapp.core.presentation.main.MainScreen
import com.suwonsmartapp.recipeapp.recipe.presentation.home.HomeScreenRoot
import com.suwonsmartapp.recipeapp.recipe.presentation.recipe_detail.RecipeDetailScreenRoot
import com.suwonsmartapp.recipeapp.recipe.presentation.saved_recipes.SavedRecipesScreenRoot
import com.suwonsmartapp.recipeapp.recipe.presentation.search_recipes.SearchRecipesScreenRoot

@Composable
fun NavigationRoot(
    modifier: Modifier = Modifier,
    deepLinkUri: String? = null,
    onDeepLinkHandled: () -> Unit = {},
) {
    val topLevelBackStack = rememberNavBackStack(Route.Splash)
    // 하단 탭 전용 내부 백스택 (딥링크로 탭을 바꿀 수 있게 여기로 끌어올림)
    val backStack = rememberNavBackStack(Route.Home)

    // 딥링크 / 앱 링크 (형식은 DeepLink.kt 참고)
    // 저장 레시피 -> 저장 레시피 탭, 상세 -> 저장 레시피 탭 위에 상세
    LaunchedEffect(deepLinkUri) {
        if (deepLinkUri != null) {
            when (val deepLink = deepLinkUri.toUri().toDeepLink()) {
                DeepLink.SavedRecipes -> {
                    topLevelBackStack.clear()
                    backStack.clear()

                    topLevelBackStack.add(Route.Main)
                    backStack.add(Route.SavedRecipes)
                }

                is DeepLink.RecipeDetail -> {
                    topLevelBackStack.clear()
                    backStack.clear()

                    topLevelBackStack.add(Route.Main)
                    backStack.add(Route.SavedRecipes)
                    topLevelBackStack.add(Route.RecipeDetail(deepLink.recipeId))
                }

                null -> Unit
            }

            // 같은 링크를 다시 열어도 LaunchedEffect가 돌도록 처리 후 비움
            onDeepLinkHandled()
        }
    }

    NavDisplay(
        modifier = modifier,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        backStack = topLevelBackStack,
        onBack = {
            if (topLevelBackStack.size > 1) {
                topLevelBackStack.removeLastOrNull()
            }
        },
        entryProvider = entryProvider {
            entry<Route.Splash> {
                SplashScreenRoot(
                    onStartClick = { topLevelBackStack.replace(Route.SignIn) },
                )
            }
            entry<Route.SignIn> {
                SignInScreenRoot(
                    onSignInSuccess = { topLevelBackStack.clearAndNavigate(Route.Main) },
                    onSignUpClick = { topLevelBackStack.replace(Route.SignUp) },
                )
            }
            entry<Route.SignUp> {
                SignUpScreenRoot(
                    onSignUpClick = { topLevelBackStack.replace(Route.Main) },
                    onSignInClick = { topLevelBackStack.replace(Route.SignIn) },
                )
            }
            entry<Route.Main> {
                MainScreen(
                    backStack = backStack,
                    body = {
                        NavDisplay(
                            entryDecorators = listOf(
                                rememberSaveableStateHolderNavEntryDecorator(),
                                rememberViewModelStoreNavEntryDecorator(),
                            ),
                            backStack = backStack,
                            onBack = {
                                if (backStack.size > 1) {
                                    backStack.removeLastOrNull()
                                }
                            },
                            entryProvider = entryProvider {
                                entry<Route.Home> {
                                    HomeScreenRoot(
                                        onSearchClick = {
                                            // 검색은 탭 밖(바깥 스택)에 push, 연타 방지
                                            if (topLevelBackStack.lastOrNull() !is Route.SearchRecipes) {
                                                topLevelBackStack.add(Route.SearchRecipes)
                                            }
                                        },
                                    )
                                }
                                entry<Route.SavedRecipes> {
                                    SavedRecipesScreenRoot(
                                        onRecipeClick = { recipeId ->
                                            // 상세는 탭 밖(바깥 스택)에 띄움, 연타 방지
                                            topLevelBackStack.removeIf { it is Route.RecipeDetail }
                                            topLevelBackStack.add(Route.RecipeDetail(recipeId))
                                        },
                                    )
                                }
                                entry<Route.Notifications> { PlaceholderScreen("Notifications") }
                                entry<Route.Profile> { PlaceholderScreen("Profile") }
                            },
                        )
                    },
                )
            }
            entry<Route.SearchRecipes> {
                SearchRecipesScreenRoot(
                    onBackClick = { topLevelBackStack.removeLastOrNull() },
                )
            }
            entry<Route.RecipeDetail> { key ->
                RecipeDetailScreenRoot(
                    recipeId = key.recipeId,
                    onBackClick = { topLevelBackStack.removeLastOrNull() },
                )
            }
        },
    )
}

// 아직 안 만든 화면 자리
@Composable
private fun PlaceholderScreen(text: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = text)
    }
}

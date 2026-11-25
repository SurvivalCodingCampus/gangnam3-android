package com.example.gangnam3.core.routing

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.gangnam3.presentation.main.MainScreen
import com.example.gangnam3.presentation.signin.SignInScreen
import com.example.gangnam3.presentation.signup.SignUpScreen
import com.example.gangnam3.presentation.splash.SplashScreen

private fun MutableList<NavKey>.replaceTop(newRoute: Route) {
    if (isNotEmpty()) {
        removeAt(lastIndex)
    }
    add(newRoute)
}

@Composable
fun NavigationRoot(
    modifier: Modifier = Modifier
) {
    val topLevelBackStack = rememberNavBackStack(Route.Splash)

    NavDisplay(
        modifier = modifier,
        backStack = topLevelBackStack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<Route.Splash> {
                SplashScreen(
                    onStartCookingClick = {
                        topLevelBackStack.replaceTop(Route.SignIn)
                    }
                )
            }

            entry<Route.SignIn> {
                SignInScreen(
                    onSignInClick = { _, _ ->
                        // 로그인 성공 시 이전 스택을 모두 제거하고 Main으로 이동
                        topLevelBackStack.clear()
                        topLevelBackStack.add(Route.Main)
                    },
                    onSignUpClick = {
                        topLevelBackStack.replaceTop(Route.SignUp)
                    }
                )
            }

            entry<Route.SignUp> {
                SignUpScreen(
                    onSignUpClick = { _, _, _ ->
                        topLevelBackStack.clear()
                        topLevelBackStack.add(Route.Main)
                    },
                    onSignInNavigateClick = {
                        topLevelBackStack.replaceTop(Route.SignIn)
                    }
                )
            }

            entry<Route.Main> {
                MainScreen()
            }
        }
    )
}
package com.suwonsmartapp.recipeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.suwonsmartapp.recipeapp.core.routing.NavigationRoot
import com.suwonsmartapp.recipeapp.presentation.home.HomeRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            // CounterScreen()
           // SplashScreen()
            // SavedRecipesScreen()
            // SearchRecipesRoot()
            //HomeRoot()
            NavigationRoot()
        }
    }
}

@Composable
fun MyComp(modifier: Modifier = Modifier) {
}

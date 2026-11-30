package com.suwonsmartapp.recipeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.suwonsmartapp.recipeapp.presentation.search_recipes.SearchRecipesRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            // CounterScreen()
           // SplashScreen()
            // SavedRecipesScreen()
            SearchRecipesRoot()
        }
    }
}

//@Composable
//fun MyComp(modifier: Modifier = Modifier) {
//}
//
//            var showSplash by rememberSaveable { mutableStateOf(true) }
//
//            if (showSplash) {
//                SplashScreen(onStartCookingClick = { showSplash = false })
//            } else {
//                SavedRecipesScreen()
//
//            //           CounterScreen()
//            }
//        }
//    }
//}

//class MainActivity : ComponentActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//
//        enableEdgeToEdge()
//        setContent {
//            //화면을 rotate하면 dialog에도 반영
//            var isOpen by rememberSaveable { mutableStateOf(false) }
//
//            Column(
//                modifier = Modifier
//                    .safeDrawingPadding()
//                    .fillMaxSize(),
//            ) {
//                Button(onClick = {
//                    isOpen = !isOpen
//                }) {
//                    Text("Dialog")
//                }
//
//                if (isOpen) {
//                    Dialog(onDismissRequest = { isOpen = false }) {
//                        Box(
//                            modifier = Modifier
//                                .size(300.dp)
//                                .background(color = Color.Red)
//                        ) {
//                            Text("나는 다이얼로그다")
//                        }
//                    }
//                }
//            }
//        }
//    }
//}

@Composable
fun MyComp(modifier: Modifier = Modifier) {
}

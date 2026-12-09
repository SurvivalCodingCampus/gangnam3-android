package com.suwonsmartapp.recipeapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.suwonsmartapp.recipeapp.core.routing.NavigationRoot

class MainActivity : ComponentActivity() {
    private var deepLinkUri by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 앱이 꺼져 있던 경우 (회전 등 재생성 땐 백스택이 복원되므로 다시 처리하지 않음)
        if (savedInstanceState == null) {
            deepLinkUri = intent.dataString
        }

        setContent {
            NavigationRoot(
                deepLinkUri = deepLinkUri,
                onDeepLinkHandled = { deepLinkUri = null },
            )
        }
    }

    // 앱이 이미 켜져 있는 경우 (singleTop이라 새 Activity 대신 여기로 들어옴)
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        deepLinkUri = intent.dataString
    }
}

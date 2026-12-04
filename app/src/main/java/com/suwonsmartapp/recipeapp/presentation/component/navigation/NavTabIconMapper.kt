package com.suwonsmartapp.recipeapp.presentation.component.navigation

import androidx.annotation.DrawableRes
import com.suwonsmartapp.recipeapp.R

// NavTab → Android drawable 리소스
@DrawableRes
fun NavTab.toIcon(): Int = when (this) {
    NavTab.Home -> R.drawable.ic_nav_home
    NavTab.Saved -> R.drawable.ic_nav_bookmark
    NavTab.Notification -> R.drawable.ic_nav_notification
    NavTab.Profile -> R.drawable.ic_nav_profile
}
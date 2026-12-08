package com.example.gangnam3.domain.model

/** 도메인 계층의 레시피 모델. data 계층 모델에 의존하지 않는다. */
data class Recipe(
    val id: Int,
    val title: String,
    val chefName: String,
    val cookingTime: String,
    val rating: Double,
    val imageUrl: String,
    val category: String = "All",
    val isBookmarked: Boolean = false
)

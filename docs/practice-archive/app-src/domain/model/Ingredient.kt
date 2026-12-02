package com.example.gangnam3.domain.model

data class Ingredient(
    val id: Int,
    val name: String,
    val amount: String,
    val imageUrl: String = ""
)
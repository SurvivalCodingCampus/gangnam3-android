package com.suwonsmartapp.recipeapp.domain.repository

interface CounterRepository {
    suspend fun getCounter(): Int
    fun increment()
    fun decrement()
}

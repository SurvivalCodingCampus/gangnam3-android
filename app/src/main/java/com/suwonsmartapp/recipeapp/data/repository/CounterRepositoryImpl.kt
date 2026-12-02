package com.suwonsmartapp.recipeapp.data.repository

import com.suwonsmartapp.recipeapp.domain.repository.CounterRepository

class CounterRepositoryImpl : CounterRepository {
    private var _count = 0

    override suspend fun getCounter(): Int {
        return _count
    }

    override fun increment() {
        _count++
    }

    override fun decrement() {
        _count--
    }
}
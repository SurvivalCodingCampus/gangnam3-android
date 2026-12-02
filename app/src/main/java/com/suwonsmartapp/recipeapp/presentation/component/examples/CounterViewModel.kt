package com.suwonsmartapp.recipeapp.presentation.component.examples

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.suwonsmartapp.recipeapp.RecipeApplication
import com.suwonsmartapp.recipeapp.domain.repository.CounterRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CounterViewModel(
    private val repository: CounterRepository
) : ViewModel() {
    private var _count = MutableStateFlow(0)
    val count = _count.asStateFlow()

    init {
        viewModelScope.launch {
            _count.value = repository.getCounter()
        }
    }

    fun increment() {
        repository.increment()

        viewModelScope.launch {
            _count.value = repository.getCounter()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val counterRepository = (this[APPLICATION_KEY] as RecipeApplication).counterRepository

                CounterViewModel(
                    repository = counterRepository
                )
            }
        }
    }
}
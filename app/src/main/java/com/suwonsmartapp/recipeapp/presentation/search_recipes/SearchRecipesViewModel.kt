package com.suwonsmartapp.recipeapp.presentation.search_recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.suwonsmartapp.recipeapp.RecipeApplication
import com.suwonsmartapp.recipeapp.data.repository.RecipeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SearchRecipesViewModel(
    private val recipeRepository: RecipeRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(SearchRecipesState())
    val state: StateFlow<SearchRecipesState> = _state.asStateFlow()

    init {
        // 화면 진입시 모든 레시피 표시
        loadRecipes()

        // 검색어가 바뀌면 debounce 후 제목 기준으로 필터링
        _state
            .map { currentState -> currentState.query }
            .debounce(300)
            .onEach { query ->
                _state.update { currentState ->
                    currentState.copy(
                        filteredRecipes = currentState.recipes.filter { recipe ->
                            recipe.title.contains(query, ignoreCase = true)
                        },
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    private fun loadRecipes() {
        viewModelScope.launch {
            _state.update { currentState ->
                currentState.copy(isLoading = true)
            }

            val result = recipeRepository.getRecipes()

            _state.update { currentState ->
                currentState.copy(
                    recipes = result,
                    filteredRecipes = result,
                    isLoading = false,
                )
            }
        }
    }

    // 검색어 입력시마다 호출
    fun onQueryChange(newQuery: String) {
        _state.update { currentState ->
            currentState.copy(query = newQuery)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val recipeRepository = (this[APPLICATION_KEY] as RecipeApplication).recipeRepository
                SearchRecipesViewModel(
                    recipeRepository = recipeRepository,
                )
            }
        }
    }
}
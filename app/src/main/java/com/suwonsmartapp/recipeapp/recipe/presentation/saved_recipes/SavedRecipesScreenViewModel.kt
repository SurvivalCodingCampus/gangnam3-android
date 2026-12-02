package com.suwonsmartapp.recipeapp.recipe.presentation.saved_recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.suwonsmartapp.recipeapp.RecipeApplication
import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.core.network.toMessage
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Recipe
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.GetSavedRecipesUseCase
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.ToggleBookmarkUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SavedRecipesScreenViewModel(
    private val getSavedRecipesUseCase: GetSavedRecipesUseCase,
    private val toggleBookmarkUseCase: ToggleBookmarkUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow<SavedRecipesState>(SavedRecipesState.Loading)
    val state: StateFlow<SavedRecipesState> = _state.asStateFlow()
    private val _unbookmarkedIds = MutableStateFlow<Set<Long>>(emptySet())
    val unbookmarkedIds: StateFlow<Set<Long>> = _unbookmarkedIds.asStateFlow()

    init {
        loadSavedRecipes()
    }

    private fun loadSavedRecipes() {
        _state.value = SavedRecipesState.Loading
        viewModelScope.launch {
            _state.value = when (val result = getSavedRecipesUseCase()) {
                is Result.Success -> SavedRecipesState.Success(recipes = result.value)
                is Result.Error -> SavedRecipesState.Error(result.error.toMessage())
            }
        }
    }

    // 목록에서 바로 빼지 않고 아이콘만 바꿔서, 실수로 눌러도 다시 북마크할 수 있게 함
    fun onBookmarkClick(recipe: Recipe) {
        viewModelScope.launch {
            val result = toggleBookmarkUseCase(recipe.id)
            if (result is Result.Success) {
                val isBookmarked = result.value
                _unbookmarkedIds.update { ids ->
                    if (isBookmarked) ids - recipe.id else ids + recipe.id
                }
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as RecipeApplication
                SavedRecipesScreenViewModel(
                    getSavedRecipesUseCase = GetSavedRecipesUseCase(
                        recipeRepository = application.recipeRepository,
                        bookmarkRepository = application.bookmarkRepository,
                    ),
                    toggleBookmarkUseCase = ToggleBookmarkUseCase(
                        bookmarkRepository = application.bookmarkRepository,
                    ),
                )
            }
        }
    }
}

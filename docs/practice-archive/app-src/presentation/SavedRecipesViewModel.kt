package com.example.gangnam3.presentation.savedrecipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gangnam3.core.util.Result
import com.example.gangnam3.domain.model.Recipe
import com.example.gangnam3.domain.use_case.GetSavedRecipesUseCase
import com.example.gangnam3.domain.use_case.ToggleBookmarkUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SavedRecipesState(
    val recipes: List<Recipe> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class SavedRecipesViewModel(
    private val getSavedRecipesUseCase: GetSavedRecipesUseCase,
    private val toggleBookmarkUseCase: ToggleBookmarkUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(SavedRecipesState())
    val state: StateFlow<SavedRecipesState> = _state.asStateFlow()

    init {
        loadSavedRecipes()
    }

    fun loadSavedRecipes() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = getSavedRecipesUseCase.execute()) {
                is Result.Success -> {
                    _state.update {
                        it.copy(
                            recipes = result.data,
                            isLoading = false
                        )
                    }
                }
                is Result.Error -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    // 북마크 아이콘 클릭 시 북마크 취소 후 최신 목록 반영
    fun onBookmarkClick(recipeId: Int) {
        viewModelScope.launch {
            when (val result = toggleBookmarkUseCase.execute(recipeId)) {
                is Result.Success -> {
                    loadSavedRecipes()
                }
                is Result.Error -> {
                    _state.update { it.copy(errorMessage = result.message) }
                }
            }
        }
    }
}
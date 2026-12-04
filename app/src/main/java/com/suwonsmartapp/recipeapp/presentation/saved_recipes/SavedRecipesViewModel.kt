package com.suwonsmartapp.recipeapp.presentation.saved_recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suwonsmartapp.recipeapp.core.Result
import com.suwonsmartapp.recipeapp.domain.use_case.GetSavedRecipesUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SavedRecipesViewModel(
    private val getSavedRecipesUseCase: GetSavedRecipesUseCase,
) : ViewModel() {
    // vmstateflow
    private val _state = MutableStateFlow(SavedRecipesState())
    val state = _state.asStateFlow()

    private val _event = MutableSharedFlow<SavedRecipesEvent>()
    val event = _event.asSharedFlow()

    init {
        loadSavedRecipes()
    }

    fun onAction(action: SavedRecipesAction) {
        when (action) {
            is SavedRecipesAction.OnRecipeClick -> onRecipeClick(action.recipeId)
            is SavedRecipesAction.ToggleBookmark -> toggleBookmark(action.recipeId)
        }
    }

    private fun onRecipeClick(recipeId: String) {
        viewModelScope.launch {
            // 상태 바꾸고 어쩌구
            // 유즈케이스 쓰고
            _event.emit(SavedRecipesEvent.NavigateToDetail(recipeId))
        }
    }

    private fun toggleBookmark(recipeId: String) {
        // 토글 눌렀다는 이벤트 발송
        viewModelScope.launch {
            _event.emit(SavedRecipesEvent.ShowErrorMessage("아직 안 만들었어요"))
        }
    }

    private fun loadSavedRecipes() {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isLoading = true,
                )
            }

            when (val result = getSavedRecipesUseCase.execute()) {
                is Result.Error -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                        )
                    }
                }

                is Result.Success -> {
                    val recipes = result.value

                    _state.update {
                        it.copy(
                            recipes = recipes,
                            isLoading = false,
                        )
                    }
                }
            }
        }
    }
}
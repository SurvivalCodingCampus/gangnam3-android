package com.suwonsmartapp.recipeapp.presentation.saved_recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suwonsmartapp.recipeapp.core.Result
import com.suwonsmartapp.recipeapp.domain.use_case.GetSavedRecipesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SavedRecipesViewModel(
    private val getSavedRecipesUseCase: GetSavedRecipesUseCase,
) : ViewModel() {

    // 상태 캡슐화 : 외부에는 읽기 전용 StateFlow 로 내보낸다
    private val _state = MutableStateFlow(SavedRecipesState())
    val state = _state.asStateFlow()

    init {
        loadSaveRecipes()
    }

    fun onRecipeClick(recipeId: String) {

    }

    fun toggleBookmark(recipeId: String) {
        // 저장 목록에서는 북마크 해제 = 목록에서 제거
        removeRecipe(recipeId)
    }

    private fun loadSaveRecipes() {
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

    // 북마크 해제 : 저장 목록에서 제거
    fun removeRecipe(recipeId: String) {
        _state.update { state ->
            state.copy(recipes = state.recipes.filterNot { it.id == recipeId })
        }
    }
}

package com.suwonsmartapp.recipeapp.recipe.presentation.saved_recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suwonsmartapp.recipeapp.R
import com.suwonsmartapp.recipeapp.core.presentation.util.UiText
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.GetSavedRecipesUseCase
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.ToggleBookmarkUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SavedRecipesViewModel(
    private val getSavedRecipesUseCase: GetSavedRecipesUseCase,
    private val toggleBookmarkUseCase: ToggleBookmarkUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(SavedRecipesState())
    val state: StateFlow<SavedRecipesState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<SavedRecipesEvent>()
    val events = _events.asSharedFlow()

    init {
        observeSavedRecipes()
    }

    fun onAction(action: SavedRecipesAction) {
        when (action) {
            is SavedRecipesAction.OnBookmarkClick -> toggleBookmark(action.recipeId)

            // 화면 이동도 이벤트로 보냄 -> 회전해도 다시 이동하지 않음
            is SavedRecipesAction.OnRecipeClick -> viewModelScope.launch {
                _events.emit(SavedRecipesEvent.NavigateToRecipeDetail(action.recipeId))
            }

            SavedRecipesAction.OnScrolledToEnd -> viewModelScope.launch {
                _events.emit(SavedRecipesEvent.ShowLastRecipeMessage)
            }
        }
    }

    // 저장된 레시피를 계속 지켜봄 -> 북마크가 바뀌면 새 목록이 자동으로 들어옴
    private fun observeSavedRecipes() {
        viewModelScope.launch {
            getSavedRecipesUseCase.execute()
                .catch {
                    _state.update {
                        it.copy(result = SavedRecipesResult.Error(UiText.StringResource(R.string.saved_recipes_load_failed)))
                    }
                }
                .collect { recipes ->
                    _state.update { it.copy(result = SavedRecipesResult.Success(recipes)) }
                }
        }
    }

    // 해제하면 Room에서 빠지고 -> Flow가 새 목록을 보내서 화면에서도 사라짐
    private fun toggleBookmark(recipeId: Long) {
        viewModelScope.launch {
            toggleBookmarkUseCase.execute(recipeId)
        }
    }
}

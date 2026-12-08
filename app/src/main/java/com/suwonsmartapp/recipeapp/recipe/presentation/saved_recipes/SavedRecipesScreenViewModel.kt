package com.suwonsmartapp.recipeapp.recipe.presentation.saved_recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

class SavedRecipesScreenViewModel(
    private val getSavedRecipesUseCase: GetSavedRecipesUseCase,
    private val toggleBookmarkUseCase: ToggleBookmarkUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(SavedRecipesUiState())
    val state: StateFlow<SavedRecipesUiState> = _state.asStateFlow()

    private val _event = MutableSharedFlow<SavedRecipesEvent>()
    val event = _event.asSharedFlow()

    init {
        observeSavedRecipes()
    }

    // 화면의 모든 이벤트는 여기 한 곳으로 들어옴
    fun onAction(action: SavedRecipesAction) {
        when (action) {
            is SavedRecipesAction.BookmarkClick -> toggleBookmark(action.recipeId)

            // 화면 이동도 이벤트로 보냄 -> 회전해도 다시 이동하지 않음
            is SavedRecipesAction.RecipeClick -> {
                viewModelScope.launch {
                    _event.emit(SavedRecipesEvent.NavigateToRecipeDetail(action.recipeId))
                }
            }
        }
    }

    // 저장된 레시피를 계속 지켜봄 -> 북마크가 바뀌면 새 목록이 자동으로 들어옴
    private fun observeSavedRecipes() {
        viewModelScope.launch {
            getSavedRecipesUseCase()
                .catch { _state.update { it.copy(result = SavedRecipesResult.Error("저장된 레시피를 불러오지 못했어요")) } }
                .collect { recipes ->
                    _state.update { it.copy(result = SavedRecipesResult.Success(recipes)) }
                }
        }
    }

    // 해제하면 Room에서 빠지고 -> Flow가 새 목록을 보내서 화면에서도 사라짐
    private fun toggleBookmark(recipeId: Long) {
        viewModelScope.launch {
            toggleBookmarkUseCase(recipeId)
        }
    }
}

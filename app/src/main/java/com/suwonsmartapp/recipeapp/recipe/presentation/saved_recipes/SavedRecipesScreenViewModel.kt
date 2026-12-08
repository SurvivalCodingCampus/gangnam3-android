package com.suwonsmartapp.recipeapp.recipe.presentation.saved_recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.core.network.toMessage
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.GetSavedRecipesUseCase
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.ToggleBookmarkUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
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
        loadSavedRecipes()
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

    private fun loadSavedRecipes() {
        _state.update { it.copy(result = SavedRecipesResult.Loading) }
        viewModelScope.launch {
            val result = when (val result = getSavedRecipesUseCase()) {
                is Result.Success -> SavedRecipesResult.Success(recipes = result.value)
                is Result.Error -> SavedRecipesResult.Error(result.error.toMessage())
            }
            _state.update { it.copy(result = result) }
        }
    }

    // 목록에서 바로 빼지 않고 아이콘만 바꿔서, 실수로 눌러도 다시 북마크할 수 있게 함
    private fun toggleBookmark(recipeId: Long) {
        viewModelScope.launch {
            val result = toggleBookmarkUseCase(recipeId)
            if (result is Result.Success) {
                val isBookmarked = result.value
                _state.update { state ->
                    val ids = state.unbookmarkedIds
                    state.copy(unbookmarkedIds = if (isBookmarked) ids - recipeId else ids + recipeId)
                }
            }
        }
    }
}

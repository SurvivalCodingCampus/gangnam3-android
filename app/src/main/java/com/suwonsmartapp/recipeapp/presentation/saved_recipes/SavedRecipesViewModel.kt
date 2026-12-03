package com.suwonsmartapp.recipeapp.presentation.saved_recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suwonsmartapp.recipeapp.core.Result
import com.suwonsmartapp.recipeapp.domain.model.Recipe
import com.suwonsmartapp.recipeapp.domain.repository.BookmarkRepository
import com.suwonsmartapp.recipeapp.domain.use_case.GetSavedRecipesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SavedRecipesViewModel(
    private val getSavedRecipesUseCase: GetSavedRecipesUseCase,
    private val bookmarkRepository: BookmarkRepository,
) : ViewModel() {

    // 상태 캡슐화 : 외부에는 읽기 전용 StateFlow 로 내보낸다
    private val _state = MutableStateFlow(SavedRecipesState())
    val state = _state.asStateFlow()

    init {
        loadSaveRecipes()
    }

    // MVI : 화면에서 일어나는 모든 이벤트를 하나의 입구로 받는다
    fun onAction(action: SavedRecipesAction) {
        when (action) {
            is SavedRecipesAction.OnRecipeClick -> onRecipeClick(action.recipeId)
            is SavedRecipesAction.ToggleBookmark -> toggleBookmark(action.recipeId)
        }
    }

    private fun onRecipeClick(recipeId: String) {
        viewModelScope.launch {
            // 상태 변경, use case 호출 등
        }
    }

    private fun toggleBookmark(recipeId: String) {
        // 저장 목록에서는 북마크 해제 = 목록에서 제거
        removeRecipe(recipeId)
    }

    // 전체 레시피 중 북마크한 것만 보여준다
    // 다른 화면에서 북마크가 바뀌면 여기 목록도 같이 바뀐다
    private suspend fun observeBookmarks(allRecipes: List<Recipe>) {
        bookmarkRepository.bookmarkedIds.collect { ids ->
            _state.update { state ->
                state.copy(
                    recipes = allRecipes.filter { it.id in ids },
                    isLoading = false,
                )
            }
        }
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
                    observeBookmarks(allRecipes = result.value)
                }
            }
        }
    }

    // 북마크 해제 : 저장 목록에서 제거
    fun removeRecipe(recipeId: String) {
        if (recipeId in bookmarkRepository.bookmarkedIds.value) {
            bookmarkRepository.toggle(recipeId)
        }
    }
}

package com.suwonsmartapp.recipeapp.recipe.presentation.recipe_detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suwonsmartapp.recipeapp.core.domain.Result
import com.suwonsmartapp.recipeapp.core.presentation.util.toUiText
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.GetRecipeDetailsUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RecipeDetailViewModel(
    private val recipeId: Long,
    private val getRecipeDetailsUseCase: GetRecipeDetailsUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow<RecipeDetailState>(RecipeDetailState.Loading)
    val state: StateFlow<RecipeDetailState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<RecipeDetailEvent>()
    val events = _events.asSharedFlow()

    init {
        loadRecipe()
    }

    fun onAction(action: RecipeDetailAction) {
        when (action) {
            // 탭은 Success일 때만 바꿀 수 있음
            is RecipeDetailAction.OnTabSelect -> _state.update { state ->
                if (state is RecipeDetailState.Success) state.copy(selectedTab = action.tab) else state
            }

            RecipeDetailAction.OnBackClick -> viewModelScope.launch { _events.emit(RecipeDetailEvent.NavigateBack) }
        }
    }

    private fun loadRecipe() {
        viewModelScope.launch {
            _state.value = when (val result = getRecipeDetailsUseCase.execute(recipeId)) {
                is Result.Success -> RecipeDetailState.Success(
                    details = result.data,
                    reviewCountText = formatReviewCount(result.data.recipe.reviewCount),
                )

                is Result.Error -> RecipeDetailState.Error(result.error.toUiText())
            }
        }
    }
}

// 13000 -> "13k", 1500 -> "1.5k", 860 -> "860"
internal fun formatReviewCount(count: Int): String {
    if (count < 1000) return count.toString()
    val thousands = count / 1000
    val hundreds = count % 1000 / 100
    return if (hundreds == 0) "${thousands}k" else "$thousands.${hundreds}k"
}

package com.suwonsmartapp.recipeapp.recipe.presentation.recipe_detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.core.network.toMessage
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.GetRecipeDetailsUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// recipeId는 화면마다 달라서 @Assisted로 화면에서 넘겨받음
@HiltViewModel(assistedFactory = RecipeDetailScreenViewModel.Factory::class)
class RecipeDetailScreenViewModel @AssistedInject constructor(
    @Assisted private val recipeId: Long,
    private val getRecipeDetailsUseCase: GetRecipeDetailsUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow<RecipeDetailState>(RecipeDetailState.Loading)
    val state: StateFlow<RecipeDetailState> = _state.asStateFlow()

    init {
        loadRecipe()
    }

    private fun loadRecipe() {
        _state.value = RecipeDetailState.Loading
        viewModelScope.launch {
            _state.value = when (val result = getRecipeDetailsUseCase(recipeId)) {
                is Result.Success -> RecipeDetailState.Success(details = result.value)
                is Result.Error -> RecipeDetailState.Error(result.error.toMessage())
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(recipeId: Long): RecipeDetailScreenViewModel
    }
}

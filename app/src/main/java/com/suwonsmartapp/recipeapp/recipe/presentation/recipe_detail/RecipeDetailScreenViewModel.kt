package com.suwonsmartapp.recipeapp.recipe.presentation.recipe_detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.suwonsmartapp.recipeapp.RecipeApplication
import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.core.network.toMessage
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.GetRecipeDetailsUseCase
import com.suwonsmartapp.recipeapp.recipe.domain.usecases.GetRecipeUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RecipeDetailScreenViewModel(
    private val recipeId: Long,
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

    companion object {
        // 화면마다 recipeId가 달라서 id를 받아 Factory를 만듦
        fun factory(recipeId: Long): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as RecipeApplication
                RecipeDetailScreenViewModel(
                    recipeId = recipeId,
                    getRecipeDetailsUseCase = GetRecipeDetailsUseCase(
                        getRecipeUseCase = GetRecipeUseCase(
                            recipeRepository = application.recipeRepository,
                        ),
                        ingredientRepository = application.ingredientRepository,
                        procedureRepository = application.procedureRepository,
                    ),
                )
            }
        }
    }
}

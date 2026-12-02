package com.example.gangnam3.presentation.recipe_details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gangnam3.core.util.Result
import com.example.gangnam3.domain.use_case.GetRecipeDetailsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RecipeDetailsViewModel(
    private val recipeId: Int,
    private val getRecipeDetailsUseCase: GetRecipeDetailsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(RecipeDetailsState(isLoading = true))
    val state: StateFlow<RecipeDetailsState> = _state.asStateFlow()

    init {
        loadRecipeDetails()
    }

    fun loadRecipeDetails() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = getRecipeDetailsUseCase.execute(recipeId)) {
                is Result.Success -> {
                    _state.update {
                        it.copy(
                            recipe = result.data.recipe,
                            ingredients = result.data.ingredients,
                            procedures = result.data.procedures,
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

    fun onTabSelect(tab: RecipeDetailTab) {
        _state.update { it.copy(selectedTab = tab) }
    }

    fun onFollowClick() {
        _state.update { it.copy(isFollowing = !it.isFollowing) }
    }
}
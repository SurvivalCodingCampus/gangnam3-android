package com.example.gangnam3.presentation.search_recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gangnam3.core.util.Result
import com.example.gangnam3.domain.model.Recipe
import com.example.gangnam3.domain.repository.RecipeRepository
import com.example.gangnam3.domain.use_case.ToggleBookmarkUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SearchRecipeViewModel(
    private val recipeRepository: RecipeRepository,
    private val toggleBookmarkUseCase: ToggleBookmarkUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(SearchUiState(isLoading = true))
    val state: StateFlow<SearchUiState> = _state.asStateFlow()

    private val _sideEffect = Channel<SearchRecipeSideEffect>(Channel.BUFFERED)
    val sideEffect = _sideEffect.receiveAsFlow()

    private var allRecipes: List<Recipe> = emptyList()

    init {
        loadRecipes()
    }

    fun onAction(action: SearchRecipeAction) {
        when (action) {
            is SearchRecipeAction.SearchKeywordChanged -> {
                updateKeywordAndFilter(query = action.query)
            }
            is SearchRecipeAction.FilterApplied -> {
                applyFilter(
                    time = action.time,
                    minRate = action.minRate,
                    category = action.category
                )
            }
            is SearchRecipeAction.BookmarkToggled -> {
                toggleBookmark(recipeId = action.recipeId)
            }
            is SearchRecipeAction.OpenFilterSheet -> {
                _state.update { it.copy(isFilterSheetVisible = true) }
            }
            is SearchRecipeAction.DismissFilterSheet -> {
                _state.update { it.copy(isFilterSheetVisible = false) }
                sendSideEffect(SearchRecipeSideEffect.DismissFilterBottomSheet)
            }
            is SearchRecipeAction.RecipeClicked -> {
                sendSideEffect(SearchRecipeSideEffect.NavigateToRecipeDetail(action.recipeId))
            }
            is SearchRecipeAction.BackClicked -> {
                sendSideEffect(SearchRecipeSideEffect.NavigateBack)
            }
        }
    }

    private fun loadRecipes() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            try {
                allRecipes = recipeRepository.getRecipes()
                _state.update {
                    it.copy(
                        isLoading = false,
                        recipes = allRecipes,
                        sectionTitle = "Recent Search"
                    )
                }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false) }
                sendSideEffect(
                    SearchRecipeSideEffect.ShowToast(
                        message = e.message ?: "네트워크 오류가 발생했습니다."
                    )
                )
            }
        }
    }

    private fun updateKeywordAndFilter(query: String) {
        val currentFilter = _state.value.filter
        val filtered = filterRecipes(
            source = allRecipes,
            query = query,
            filter = currentFilter
        )
        _state.update {
            it.copy(
                query = query,
                recipes = filtered,
                sectionTitle = if (query.isBlank()) "Recent Search" else "Search Results"
            )
        }
    }

    private fun applyFilter(time: String, minRate: Int, category: String) {
        val nextFilter = SearchFilter(
            time = time,
            minRate = minRate,
            category = category
        )
        val filtered = filterRecipes(
            source = allRecipes,
            query = _state.value.query,
            filter = nextFilter
        )
        _state.update {
            it.copy(
                filter = nextFilter,
                recipes = filtered,
                isFilterSheetVisible = false
            )
        }
        sendSideEffect(SearchRecipeSideEffect.DismissFilterBottomSheet)
    }

    private fun toggleBookmark(recipeId: String) {
        val numericId = recipeId.toIntOrNull()
        if (numericId == null) {
            sendSideEffect(SearchRecipeSideEffect.ShowToast("잘못된 레시피 ID입니다."))
            return
        }

        viewModelScope.launch {
            when (val result = toggleBookmarkUseCase.execute(numericId)) {
                is Result.Success -> {
                    allRecipes = allRecipes.map { recipe ->
                        if (recipe.id == numericId) {
                            recipe.copy(isBookmarked = !recipe.isBookmarked)
                        } else {
                            recipe
                        }
                    }
                    _state.update { current ->
                        current.copy(
                            recipes = filterRecipes(
                                source = allRecipes,
                                query = current.query,
                                filter = current.filter
                            )
                        )
                    }
                }
                is Result.Error -> {
                    sendSideEffect(SearchRecipeSideEffect.ShowToast(result.message))
                }
            }
        }
    }

    private fun filterRecipes(
        source: List<Recipe>,
        query: String,
        filter: SearchFilter
    ): List<Recipe> {
        return source.filter { recipe ->
            val matchesQuery = query.isBlank() ||
                    recipe.title.contains(query, ignoreCase = true) ||
                    recipe.chefName.contains(query, ignoreCase = true)
            val matchesRate = recipe.rating >= filter.minRate
            val matchesTime = filter.time == "All" || recipe.cookingTime.contains(filter.time, ignoreCase = true)
            val matchesCategory = filter.category == "All" ||
                    recipe.title.contains(filter.category, ignoreCase = true)
            matchesQuery && matchesRate && matchesTime && matchesCategory
        }
    }

    private fun sendSideEffect(effect: SearchRecipeSideEffect) {
        viewModelScope.launch {
            _sideEffect.send(effect)
        }
    }
}
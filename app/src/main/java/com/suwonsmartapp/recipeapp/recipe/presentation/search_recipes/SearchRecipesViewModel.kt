package com.suwonsmartapp.recipeapp.recipe.presentation.search_recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suwonsmartapp.recipeapp.core.domain.DataError
import com.suwonsmartapp.recipeapp.core.domain.Result
import com.suwonsmartapp.recipeapp.core.presentation.util.toUiText
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Recipe
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.RecipeRepository
import com.suwonsmartapp.recipeapp.recipe.presentation.model.FilterCategory
import com.suwonsmartapp.recipeapp.recipe.presentation.model.FilterTime
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// 단순 1:1 호출이라 UseCase 없이 Repository를 바로 씀
class SearchRecipesViewModel(
    private val recipeRepository: RecipeRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(SearchRecipesState())
    val state: StateFlow<SearchRecipesState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<SearchRecipesEvent>()
    val events = _events.asSharedFlow()

    init {
        observeSearch()
    }

    // 검색어나 필터가 바뀌면 다시 불러옴
    @OptIn(FlowPreview::class) // debounce가 아직 실험적 API라 필요
    private fun observeSearch() {
        viewModelScope.launch {
            combine(
                // 실제로 바뀔 때만 통과 -> 빈 검색어는 바로, 입력 중일 때만 0.5초 대기
                _state
                    .map { it.query }
                    .distinctUntilChanged()
                    .debounce { if (it.isBlank()) 0L else 500L },
                // 필터는 _state에서 꺼내 씀 (실제로 바뀔 때만 통과)
                _state
                    .map { it.filter }
                    .distinctUntilChanged(),
            ) { query, filter ->
                query.trim() to filter
            }.collectLatest { (query, filter) -> // 새 값이 오면 이전 요청은 자동 취소
                _state.update { it.copy(result = SearchResult.Loading) }

                val result = if (query.isEmpty() && filter.isEmpty) {
                    // 조건이 없으면 최근 검색
                    // TODO: 최근 검색 기능이 생기면 교체. 지금은 임시로 전체 목록
                    recipeRepository.getRecipes()
                } else {
                    recipeRepository.getRecipes(
                        query = query.ifEmpty { null },
                        rate = filter.rate?.value,
                        category = if (filter.category == FilterCategory.ALL) null else filter.category.label,
                        sort = if (filter.time == FilterTime.ALL) null else filter.time.label.lowercase(),
                    )
                }
                updateRecipes(result)
            }
        }
    }

    fun onAction(action: SearchRecipesAction) {
        when (action) {
            is SearchRecipesAction.OnQueryChange -> {
                _state.update { it.copy(query = action.query) }
            }

            is SearchRecipesAction.OnFilterApply -> {
                val filter = FilterSearchState(
                    time = action.time,
                    rate = action.minRate,
                    category = action.category,
                )
                _state.update { it.copy(filter = filter, isFilterSheetVisible = false) }
                // 필터 적용 이벤트 발송 (한 번만 소비되는 일회성 이벤트)
                viewModelScope.launch {
                    _events.emit(SearchRecipesEvent.ShowFilterAppliedMessage)
                }
            }

            SearchRecipesAction.OnFilterClick -> {
                _state.update { it.copy(isFilterSheetVisible = true) }
            }

            SearchRecipesAction.OnFilterDismiss -> {
                _state.update { it.copy(isFilterSheetVisible = false) }
                // 필터 취소 이벤트 발송
                viewModelScope.launch {
                    _events.emit(SearchRecipesEvent.ShowFilterCanceledMessage)
                }
            }

            // 화면 이동도 이벤트로 보냄 -> 회전해도 다시 이동하지 않음
            SearchRecipesAction.OnBackClick -> {
                viewModelScope.launch {
                    _events.emit(SearchRecipesEvent.NavigateBack)
                }
            }
        }
    }

    private fun updateRecipes(result: Result<List<Recipe>, DataError.Network>) {
        val searchResult = when (result) {
            is Result.Success -> SearchResult.Success(result.data)
            is Result.Error -> SearchResult.Error(result.error.toUiText())
        }

        _state.update { it.copy(result = searchResult) }
    }
}

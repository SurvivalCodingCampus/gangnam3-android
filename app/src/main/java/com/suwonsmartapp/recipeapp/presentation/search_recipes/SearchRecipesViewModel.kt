package com.suwonsmartapp.recipeapp.presentation.search_recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.suwonsmartapp.recipeapp.RecipeApplication
import com.suwonsmartapp.recipeapp.domain.repository.BookmarkRepository
import com.suwonsmartapp.recipeapp.domain.repository.RecipeRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.milliseconds

class SearchRecipesViewModel(
    private val recipeRepository: RecipeRepository,
    private val bookmarkRepository: BookmarkRepository,
) : ViewModel() {
    private var searchJob: Job? = null

    private val _state = MutableStateFlow(SearchUiState())
    val state: StateFlow<SearchUiState> = _state.asStateFlow()

    // 1회성 이벤트 : Channel 은 받은 쪽이 한 번 꺼내면 사라진다
    private val _sideEffect = Channel<SearchSideEffect>(Channel.BUFFERED)
    val sideEffect: Flow<SearchSideEffect> = _sideEffect.receiveAsFlow()

    init {
        viewModelScope.launch {
            loadRecipes()
        }
        // 북마크는 저장소가 원본이다 (Home, Saved 화면과 공유)
        viewModelScope.launch {
            bookmarkRepository.bookmarkedIds.collect { ids ->
                _state.update { it.copy(bookmarkedIds = ids) }
            }
        }
    }

    // 유저 액션은 모두 여기로 들어온다
    fun onAction(action: SearchRecipesAction) {
        when (action) {
            is SearchRecipesAction.SearchKeywordChanged -> searchKeywordChanged(action.query)
            is SearchRecipesAction.FilterApplied -> filterApplied(
                time = action.time,
                minRate = action.minRate,
                category = action.category,
            )

            is SearchRecipesAction.BookmarkToggled -> bookmarkToggled(action.recipeId)
        }
    }

    private fun searchKeywordChanged(query: String) {
        _state.update { it.copy(query = query) }
        filterWithDebounce()
    }

    private fun filterApplied(time: String, minRate: Int, category: String) {
        val filter = FilterSearchState(
            time = FilterTime.entries.find { it.name == time } ?: FilterTime.ALL,
            // 0 이하는 별점 필터 없음
            rate = minRate.takeIf { it > 0 },
            category = FilterCategory.entries.find { it.name == category } ?: FilterCategory.ALL,
        )
        _state.update { it.copy(filterSearchState = filter) }
        filterWithDebounce()

        // 필터를 적용했으니 바텀시트를 닫으라고 화면에 알린다
        viewModelScope.launch {
            _sideEffect.send(SearchSideEffect.CloseBottomSheet)
        }
    }

    private fun bookmarkToggled(recipeId: String) {
        bookmarkRepository.toggle(recipeId)
    }

    private fun filterWithDebounce() {
        searchJob?.cancel() // 이전 타이머 취소

        searchJob = viewModelScope.launch {
            delay(DEBOUNCE_MILLIS.milliseconds)
            filterRecipes()
        }
    }

    private fun filterRecipes() {
        val filteredRecipes = _state.value.recipes
            .filter {
                it.title.lowercase()
                    .contains(_state.value.query.lowercase())
            }
            .filter {
                it.rating >= (_state.value.filterSearchState.rate ?: 1)
            }

        _state.update {
            it.copy(
                filteredRecipes = filteredRecipes
            )
        }
    }

    private suspend fun loadRecipes() {
        _state.update { it.copy(isLoading = true) }
        try {
            val recipes = recipeRepository.getRecipes()
            _state.update {
                it.copy(
                    recipes = recipes,
                    filteredRecipes = recipes,
                    isLoading = false,
                )
            }
        } catch (e: CancellationException) {
            throw e // 코루틴 취소는 에러로 삼키지 않는다
        } catch (e: Exception) {
            _state.update { it.copy(isLoading = false) }
            _sideEffect.send(SearchSideEffect.ShowNetworkErrorToast)
        }
    }

    companion object {
        const val DEBOUNCE_MILLIS = 300L

        val Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as RecipeApplication
                SearchRecipesViewModel(
                    recipeRepository = application.recipeRepository,
                    bookmarkRepository = application.bookmarkRepository,
                )
            }
        }
    }

    override fun onCleared() {
        searchJob?.cancel()
        searchJob = null
    }
}
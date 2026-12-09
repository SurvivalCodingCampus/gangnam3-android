package com.suwonsmartapp.recipeapp.recipe.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suwonsmartapp.recipeapp.core.network.Result
import com.suwonsmartapp.recipeapp.profile.domain.repositories.UserRepository
import com.suwonsmartapp.recipeapp.recipe.domain.entities.Recipe
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.BookmarkRepository
import com.suwonsmartapp.recipeapp.recipe.presentation.model.FilterCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeScreenViewModel(
    private val bookmarkRepository: BookmarkRepository,
    private val userRepository: UserRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        observeCategory()
        loadUser()
    }

    // 헤더에 보여줄 유저 이름, 프로필 사진
    private fun loadUser() {
        viewModelScope.launch {
            val result = userRepository.getUser()
            if (result is Result.Success) {
                _state.update { it.copy(user = result.value) }
            }
        }
    }

    // 카테고리가 바뀌면 그 카테고리의 북마크를 지켜봄
    // collectLatest: 카테고리가 또 바뀌면 이전 카테고리 구독은 취소하고 새로 구독
    private fun observeCategory() {
        viewModelScope.launch {
            _state
                .map { it.selectedCategory }
                .distinctUntilChanged()
                .collectLatest { category ->
                    _state.update { it.copy(result = HomeResult.Loading) }

                    val selectedCategory = if (category == FilterCategory.ALL) {
                        null
                    } else {
                        category.label
                    }

                    // ALL이면 카테고리 조건 없이 북마크 전체
                    // 북마크가 바뀌면(Room) 새 목록이 자동으로 들어옴
                    bookmarkRepository.getBookmarkedRecipes(category = selectedCategory)
                        .catch { _state.update { it.copy(result = HomeResult.Error("북마크를 불러오지 못했어요")) } }
                        .collect { recipes ->
                            _state.update { it.copy(result = HomeResult.Success(recipes)) }
                        }
                }
        }
    }

    fun onSelectCategory(category: FilterCategory) {
        _state.update { it.copy(selectedCategory = category) }
    }

    fun onBookmarkClick(recipe: Recipe) {
        _state.update { state ->
            val ids = state.unbookmarkedIds
            state.copy(
                unbookmarkedIds = if (recipe.id in ids) {
                    ids - recipe.id
                } else {
                    ids + recipe.id
                },
            )
        }
    }
}

package com.suwonsmartapp.recipeapp.recipe.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suwonsmartapp.recipeapp.R
import com.suwonsmartapp.recipeapp.core.domain.onSuccess
import com.suwonsmartapp.recipeapp.core.presentation.util.UiText
import com.suwonsmartapp.recipeapp.profile.domain.repositories.UserRepository
import com.suwonsmartapp.recipeapp.recipe.domain.repositories.BookmarkRepository
import com.suwonsmartapp.recipeapp.recipe.presentation.model.FilterCategory
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// 단순 1:1 호출이라 UseCase 없이 Repository를 바로 씀
class HomeViewModel(
    private val bookmarkRepository: BookmarkRepository,
    private val userRepository: UserRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<HomeEvent>()
    val events = _events.asSharedFlow()

    init {
        observeCategory()
        loadUser()
    }

    fun onAction(action: HomeAction) {
        when (action) {
            is HomeAction.OnCategorySelect -> _state.update { it.copy(selectedCategory = action.category) }
            is HomeAction.OnBookmarkClick -> toggleBookmark(action.recipeId)
            HomeAction.OnSearchClick -> viewModelScope.launch { _events.emit(HomeEvent.NavigateToSearch) }
            HomeAction.OnFilterClick -> Unit
        }
    }

    // 헤더에 보여줄 유저 이름, 프로필 사진 (실패하면 비워둠)
    private fun loadUser() {
        viewModelScope.launch {
            userRepository.getUser()
                .onSuccess { user -> _state.update { it.copy(user = user) } }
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

                    // ALL이면 카테고리 조건 없이 북마크 전체
                    val selectedCategory = if (category == FilterCategory.ALL) null else category.label

                    // 북마크가 바뀌면(Room) 새 목록이 자동으로 들어옴
                    bookmarkRepository.getBookmarkedRecipes(category = selectedCategory)
                        .catch {
                            _state.update {
                                it.copy(result = HomeResult.Error(UiText.StringResource(R.string.home_bookmark_load_failed)))
                            }
                        }
                        .collect { recipes ->
                            _state.update { it.copy(result = HomeResult.Success(recipes)) }
                        }
                }
        }
    }

    private fun toggleBookmark(recipeId: Long) {
        _state.update { state ->
            val ids = state.unbookmarkedIds
            state.copy(unbookmarkedIds = if (recipeId in ids) ids - recipeId else ids + recipeId)
        }
    }
}

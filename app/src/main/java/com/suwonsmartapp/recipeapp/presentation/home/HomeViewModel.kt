package com.suwonsmartapp.recipeapp.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.suwonsmartapp.recipeapp.RecipeApplication
import com.suwonsmartapp.recipeapp.domain.repository.BookmarkRepository
import com.suwonsmartapp.recipeapp.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel constructor(
    private val recipeRepository: RecipeRepository,
    private val bookmarkRepository: BookmarkRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val recipes = recipeRepository.getRecipes()
            _state.update { it.copy(recipes = recipes) }
        }
        // 북마크는 저장소가 원본이다 (Search, Saved 화면과 공유)
        viewModelScope.launch {
            bookmarkRepository.bookmarkedIds.collect { ids ->
                _state.update { it.copy(bookmarkedIds = ids) }
            }
        }
    }

    fun onSelectCategory(category: RecipeCategory) {
        _state.update { it.copy(selectedCategory = category) }
    }

    fun onBookmarkClick(recipeId: String) {
        bookmarkRepository.toggle(recipeId)
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as RecipeApplication
                HomeViewModel(
                    recipeRepository = application.recipeRepository,
                    bookmarkRepository = application.bookmarkRepository,
                )
            }
        }
    }
}
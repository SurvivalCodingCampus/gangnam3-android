package com.suwonsmartapp.recipeapp.presentation.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.suwonsmartapp.recipeapp.RecipeApplication
import com.suwonsmartapp.recipeapp.domain.repository.RecipeRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel constructor(
    private val recipeRepository: RecipeRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val recipes = recipeRepository.getRecipes()
                _state.update { it.copy(recipes = recipes) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // 서버 연결 실패 등 네트워크 오류로 앱이 죽지 않도록 처리
                Log.e("HomeViewModel", "레시피 로드 실패", e)
            }
        }
    }

    fun onSelectCategory(category: RecipeCategory) {
        _state.update { it.copy(selectedCategory = category) }
    }

    fun onBookmarkClick(recipeId: String) {
        _state.update {
            val ids = it.bookmarkedIds
            it.copy(bookmarkedIds = if (recipeId in ids) ids - recipeId else ids + recipeId)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as RecipeApplication
                HomeViewModel(application.recipeRepository)
            }
        }
    }
}

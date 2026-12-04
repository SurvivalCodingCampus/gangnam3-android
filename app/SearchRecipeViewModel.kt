private val _event = MutableSharedFlow<SearchRecipeEvent>()
val event: SharedFlow<SearchRecipeEvent> = _event.asSharedFlow()

fun onAction(action: SearchRecipeAction) {
    when (action) {
        is SearchRecipeAction.FilterApplied -> {
            val nextFilter = SearchFilter(
                time = action.time,
                minRate = action.minRate,
                category = action.category
            )
            _state.update {
                it.copy(
                    filter = nextFilter,
                    recipes = filterRecipes(allRecipes, it.query, nextFilter),
                    isFilterSheetVisible = false
                )
            }
            emitEvent(SearchRecipeEvent.ShowSnackbar("필터가 적용되었습니다"))
        }

        is SearchRecipeAction.FilterCancelled -> {
            _state.update { it.copy(isFilterSheetVisible = false) }
            emitEvent(SearchRecipeEvent.ShowSnackbar("필터가 취소되었습니다"))
        }

        // ... 다른 액션 처리 ...
    }
}

private fun emitEvent(event: SearchRecipeEvent) {
    viewModelScope.launch {
        _event.emit(event)
    }
}
package com.suwonsmartapp.recipeapp.data

import android.util.Log
import com.example.gangnam3.data.model.Recipe as PracticeRecipe
import com.example.gangnam3.data.repository.RecipeRepository as PracticeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach

/**
 * Room 저장소를 홈·검색 화면의 저장소 규격에 맞추는 어댑터.
 *
 * 레시피와 북마크를 하나로 합쳐 내보내므로, 어느 화면에서 북마크를 바꿔도 함께 갱신된다.
 */
class RoomPracticeRepository(
    private val recipes: Flow<List<Recipe>>,
    private val bookmarks: Flow<List<String>>
) : PracticeRepository {
    /** 앱에서 쓰는 생성자. 주 생성자는 테스트에서 실패하는 Flow를 넣을 때 쓴다. */
    constructor(room: RoomRecipeRepository) : this(room.recipeFlow, room.bookmarkFlow)

    override fun observeRecipes(): Flow<List<PracticeRecipe>> {
        // 북마크 조회만 실패하면 마지막 값을 유지해 레시피 목록까지 사라지지 않게 한다.
        var lastBookmarks = emptyList<String>()
        val safeBookmarks = bookmarks
            .onEach { lastBookmarks = it }
            .catch { e ->
                Log.e("RoomPracticeRepository", "북마크 조회 실패", e)
                emit(lastBookmarks)
            }
        return combine(recipes, safeBookmarks) { list, saved ->
            // Room의 id는 문자열이라 화면용 숫자 id는 순서로 만들고, 원래 id는 sourceId에 담는다.
            list.mapIndexed { index, recipe -> recipe.toPractice(index + 1, recipe.id in saved) }
        }.catch { e ->
            // 원인을 기록하고, 화면이 오류를 표시하도록 다시 던진다.
            Log.e("RoomPracticeRepository", "레시피 조회 실패", e)
            throw e
        }
    }

    override suspend fun getSavedRecipes(): List<PracticeRecipe> = observeRecipes().first()
}

private fun Recipe.toPractice(number: Int, bookmarked: Boolean) = PracticeRecipe(
    id = number,
    title = title,
    chefName = chef,
    cookingTime = "$cookingMinutes min",
    rating = rating,
    imageUrl = thumbnailUrl.orEmpty(),
    category = category.label,
    isBookmarked = bookmarked,
    sourceId = id,
    emoji = emoji
)

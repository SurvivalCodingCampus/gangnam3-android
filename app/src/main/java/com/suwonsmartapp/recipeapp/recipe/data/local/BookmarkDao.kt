package com.suwonsmartapp.recipeapp.recipe.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// saved_recipes 테이블에 접근하는 함수 모음 (SQL은 Room이 만들어줌)
// 화면용 조회에서는 해제된(isDeleted = 1) 레시피를 뺌
@Dao
interface BookmarkDao {
    // Flow: 테이블이 바뀔 때마다 새 목록을 자동으로 보내줌
    @Query("SELECT * FROM saved_recipes WHERE isDeleted = 0")
    fun observeSavedRecipes(): Flow<List<SavedRecipeEntity>>

    // COLLATE NOCASE: 대소문자 구분 없이 비교 (chinese == Chinese)
    @Query("SELECT * FROM saved_recipes WHERE isDeleted = 0 AND category = :category COLLATE NOCASE")
    fun observeSavedRecipesByCategory(category: String): Flow<List<SavedRecipeEntity>>

    @Query("SELECT id FROM saved_recipes WHERE isDeleted = 0")
    suspend fun getSavedRecipeIds(): List<Long>

    // ----- 동기화용 -----

    // 서버에 아직 못 보낸 변경 (추가 + 해제 둘 다)
    @Query("SELECT * FROM saved_recipes WHERE isSynced = 0")
    suspend fun getUnsyncedRecipes(): List<SavedRecipeEntity>

    // 같은 id가 이미 있으면 새 정보로 덮어씀
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(recipe: SavedRecipeEntity)

    // 해제: 바로 지우지 않고 표시만 (서버에 삭제를 보내야 하니까)
    @Query("UPDATE saved_recipes SET isDeleted = 1, isSynced = 0 WHERE id = :recipeId")
    suspend fun markDeleted(recipeId: Long)

    @Query("UPDATE saved_recipes SET isSynced = 1 WHERE id = :recipeId")
    suspend fun markSynced(recipeId: Long)

    @Query("DELETE FROM saved_recipes WHERE id = :recipeId")
    suspend fun delete(recipeId: Long)

    // 서버 목록에 없는 동기화 완료 레시피 삭제 (다른 기기에서 해제한 경우)
    @Query("DELETE FROM saved_recipes WHERE isSynced = 1 AND id NOT IN (:remoteIds)")
    suspend fun deleteSyncedNotIn(remoteIds: List<Long>)
}

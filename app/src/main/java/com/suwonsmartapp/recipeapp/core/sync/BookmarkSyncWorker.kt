package com.suwonsmartapp.recipeapp.core.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.suwonsmartapp.recipeapp.recipe.data.repositories.OfflineFirstBookmarkRepository

// WorkManager가 실행하는 동기화 작업
// 생성자 주입: RecipeApplication의 workManagerFactory()가 Koin으로 Worker를 만들어 줌
class BookmarkSyncWorker(
    context: Context,
    params: WorkerParameters,
    private val bookmarkRepository: OfflineFirstBookmarkRepository,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val isSuccess = bookmarkRepository.sync()
        // retry: 실패하면 WorkManager가 시간 간격을 점점 늘려가며 다시 실행해줌
        return if (isSuccess) Result.success() else Result.retry()
    }
}

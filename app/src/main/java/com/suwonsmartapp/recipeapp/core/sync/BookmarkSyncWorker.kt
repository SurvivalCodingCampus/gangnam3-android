package com.suwonsmartapp.recipeapp.core.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.suwonsmartapp.recipeapp.recipe.data.repositories.OfflineFirstBookmarkRepository
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

// WorkManager가 실행하는 동기화 작업
// KoinComponent: Worker는 WorkManager가 만들어서 생성자로 못 받으니 inject()로 꺼내 씀
class BookmarkSyncWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params), KoinComponent {
    private val bookmarkRepository: OfflineFirstBookmarkRepository by inject()

    override suspend fun doWork(): Result {
        val isSuccess = bookmarkRepository.sync()
        // retry: 실패하면 WorkManager가 시간 간격을 점점 늘려가며 다시 실행해줌
        return if (isSuccess) Result.success() else Result.retry()
    }
}

package com.suwonsmartapp.recipeapp.core.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

// WorkManager에 동기화 작업(BookmarkSyncWorker)을 등록
// - 네트워크가 연결돼 있을 때만 실행됨 (오프라인이면 연결될 때까지 기다림)
// - 앱이 꺼져 있어도 WorkManager가 알아서 실행해줌
class WorkManagerSyncRequester(
    private val context: Context,
) : SyncRequester {
    override fun requestSync() {
        val request = OneTimeWorkRequestBuilder<BookmarkSyncWorker>()
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build(),
            )
            .build()

        // 같은 이름의 작업은 하나만 -> 새로 요청하면 기존 것을 바꿔치기 (여러 번 눌러도 한 번만 실행)
        WorkManager.getInstance(context).enqueueUniqueWork(
            SYNC_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }

    private companion object {
        const val SYNC_WORK_NAME = "BookmarkSync"
    }
}

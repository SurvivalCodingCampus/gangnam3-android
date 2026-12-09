package com.suwonsmartapp.recipeapp.core.sync

// "서버랑 동기화 좀 해줘"라고 부탁하는 역할
// 실제 실행은 WorkManagerSyncRequester가 함 (테스트에서는 아무것도 안 하는 가짜를 넣음)
fun interface SyncRequester {
    fun requestSync()
}

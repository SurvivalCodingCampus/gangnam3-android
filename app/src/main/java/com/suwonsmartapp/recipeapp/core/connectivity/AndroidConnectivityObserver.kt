package com.suwonsmartapp.recipeapp.core.connectivity

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.shareIn

// ConnectivityManager의 콜백을 SharedFlow로 바꿔서 제공 (Koin single로 앱 전체에서 하나)
class AndroidConnectivityObserver(
    context: Context,
    // 공유 Flow가 돌아갈 scope -> 특정 화면에 묶이지 않게 앱이 살아있는 동안 유지
    // SupervisorJob: 이 scope의 코루틴 하나가 실패해도 다른 코루틴은 계속 돎
    scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
) : ConnectivityObserver {
    private val connectivityManager = context.getSystemService(ConnectivityManager::class.java)

    // callbackFlow: 콜백이 올 때마다 trySend로 Flow에 값을 흘려보냄
    // shareIn: 여러 곳에서 구독해도 콜백은 하나만 등록하고 값을 나눠 줌
    override val isConnectedFlow: SharedFlow<Boolean> = callbackFlow {
        val callback = object : ConnectivityManager.NetworkCallback() {
            // 네트워크 연결됨
            override fun onAvailable(network: Network) {
                // 콜백은 일반 함수라 suspend인 send 대신 trySend 사용 (호출 순서대로 들어감)
                trySend(true)
            }

            // 네트워크 끊김 (비행기 모드 등)
            override fun onLost(network: Network) {
                trySend(false)
            }
        }

        // 연결이 없으면 콜백이 안 오므로 처음 상태는 직접 확인해서 보냄
        // (여기는 callbackFlow 블록 안이라 send 사용 가능)
        send(isCurrentlyConnected())
        connectivityManager.registerDefaultNetworkCallback(callback)

        // 공유가 멈추면(구독자가 모두 사라지면) 콜백 해제 -> 메모리 누수 방지
        awaitClose {
            connectivityManager.unregisterNetworkCallback(callback)
        }
    }
    .distinctUntilChanged() // 같은 값이 연속으로 오면 한 번만
    .shareIn(
        scope = scope,
        // 첫 구독자가 생기면 시작, 구독자가 0명이 되면 바로 멈춤
        // replayExpirationMillis = 0 -> 멈추는 즉시 replay 값도 지움 (다시 시작하면 진짜 현재 상태부터 받음)
        started = SharingStarted.WhileSubscribed(replayExpirationMillis = 0),
        // 마지막 상태 1개를 기억 -> 늦게 구독한 곳도 현재 상태를 바로 받음
        replay = 1,
    )

    // 지금 이 순간 연결돼 있는지 한 번 확인 (이후 변화는 콜백으로 받음)
    private fun isCurrentlyConnected(): Boolean {
        // 지금 기본으로 쓰는 연결 (와이파이/모바일 등), 없으면 null -> 비행기 모드 등
        val network = connectivityManager.activeNetwork ?: return false
        // 그 연결이 할 수 있는 것들 (인터넷 가능 여부, 와이파이인지 셀룰러인지 등)
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        // 인터넷에 접속할 수 있는 연결인지
        // (실제로 인터넷이 되는지까지 확인하려면 NET_CAPABILITY_VALIDATED)
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}

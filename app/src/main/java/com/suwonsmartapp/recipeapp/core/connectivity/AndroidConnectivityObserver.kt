package com.suwonsmartapp.recipeapp.core.connectivity

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

// ConnectivityManager의 콜백을 Flow로 바꿔서 제공
class AndroidConnectivityObserver(
    context: Context,
) : ConnectivityObserver {
    private val connectivityManager = context.getSystemService(ConnectivityManager::class.java)

    // callbackFlow: 콜백이 올 때마다 send로 Flow에 값을 흘려보냄
    override val isConnected: Flow<Boolean> = callbackFlow {
        val callback = object : ConnectivityManager.NetworkCallback() {
            // 네트워크 연결됨
            override fun onAvailable(network: Network) {
                // 콜백은 일반 함수라 send(suspend)를 바로 못 씀 -> launch로 코루틴 열어서 호출
                launch { send(true) }
            }

            // 네트워크 끊김 (비행기 모드 등)
            override fun onLost(network: Network) {
                launch { send(false) }
            }
        }

        // 콜백은 "바뀔 때"만 오므로 처음 상태는 직접 확인해서 보냄
        send(isCurrentlyConnected())
        connectivityManager.registerDefaultNetworkCallback(callback)

        // 구독이 끝나면(화면/ViewModel 종료) 콜백 해제 -> 메모리 누수 방지
        awaitClose {
            connectivityManager.unregisterNetworkCallback(callback)
        }
    }.distinctUntilChanged() // 같은 값이 연속으로 오면 한 번만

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

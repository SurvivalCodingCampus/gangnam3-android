package com.suwonsmartapp.recipeapp.core.di

import com.suwonsmartapp.recipeapp.core.connectivity.AndroidConnectivityObserver
import com.suwonsmartapp.recipeapp.core.connectivity.ConnectivityObserver
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

// staging flavor 전용 모듈 (src/staging 소스셋)
// 빌드 변형마다 다른 구현체를 넣고 싶으면 이 파일만 바꾸면 됨
val networkModule = module {
    single<ConnectivityObserver> { AndroidConnectivityObserver(androidContext()) }
}

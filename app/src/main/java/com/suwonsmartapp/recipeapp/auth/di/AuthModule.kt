package com.suwonsmartapp.recipeapp.auth.di

import com.suwonsmartapp.recipeapp.auth.data.datasources.AuthDataSource
import com.suwonsmartapp.recipeapp.auth.data.datasources.FakeAuthDataSource
import com.suwonsmartapp.recipeapp.auth.data.repositories.RemoteAuthRepository
import com.suwonsmartapp.recipeapp.auth.domain.repositories.AuthRepository
import com.suwonsmartapp.recipeapp.auth.presentation.sign_in.SignInViewModel
import com.suwonsmartapp.recipeapp.auth.presentation.sign_up.SignUpViewModel
import com.suwonsmartapp.recipeapp.auth.presentation.splash.SplashViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val authDataModule = module {
    // Fake는 생성자 기본값을 써야 해서 람다로 직접 생성 (singleOf는 모든 파라미터를 get()으로 찾으려다 크래시)
    // 개발 중: 아무것도 안 쳐도 Sign In 버튼만 누르면 통과
    single<AuthDataSource> { FakeAuthDataSource(skipValidation = true) }
    singleOf(::RemoteAuthRepository) bind AuthRepository::class
}

val authPresentationModule = module {
    viewModelOf(::SplashViewModel)
    viewModelOf(::SignInViewModel)
    // SavedStateHandle은 Koin이 알아서 넣어줌
    viewModelOf(::SignUpViewModel)
}

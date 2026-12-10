package com.suwonsmartapp.recipeapp.profile.di

import com.suwonsmartapp.recipeapp.profile.data.datasources.FakeUserDataSource
import com.suwonsmartapp.recipeapp.profile.data.datasources.UserDataSource
import com.suwonsmartapp.recipeapp.profile.data.repositories.RemoteUserRepository
import com.suwonsmartapp.recipeapp.profile.domain.repositories.UserRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val profileDataModule = module {
    single<UserDataSource> { FakeUserDataSource() }
    singleOf(::RemoteUserRepository) bind UserRepository::class
}

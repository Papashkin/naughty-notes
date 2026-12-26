package com.antsfamily.naughtynotes.di

import com.antsfamily.naughtynotes.design.navigation.INavigationManager
import com.antsfamily.naughtynotes.design.navigation.NavigationManagerImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NavigationModule {

    @Binds
    @Singleton
    abstract fun bindNavigationManager(navigationManagerImpl: NavigationManagerImpl): INavigationManager
}
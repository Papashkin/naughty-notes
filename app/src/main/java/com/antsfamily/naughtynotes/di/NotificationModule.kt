package com.antsfamily.naughtynotes.di

import com.antsfamily.naughtynotes.presentation.notification.AppNotificationManagerImpl
import com.antsfamily.naughtynotes.presentation.notification.IAppNotificationManager
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NotificationModule {

    @Binds
    @Singleton
    abstract fun bindAppNotificationManager(appNotificationManagerImpl: AppNotificationManagerImpl): IAppNotificationManager
}
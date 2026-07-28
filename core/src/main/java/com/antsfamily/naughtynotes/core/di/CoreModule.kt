package com.antsfamily.naughtynotes.core.di

import android.content.Context
import com.antsfamily.naughtynotes.core.biometrics.AppBiometricManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
object CoreModule {

    @Singleton
    @Provides
    fun provideAppBiometricManager(@ApplicationContext appContext: Context): AppBiometricManager =
        AppBiometricManager(appContext)
}

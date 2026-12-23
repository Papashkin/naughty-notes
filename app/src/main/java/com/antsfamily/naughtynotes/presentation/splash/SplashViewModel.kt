package com.antsfamily.naughtynotes.presentation.splash

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antsfamily.domain.GetSecuritySettingsUseCase
import com.antsfamily.domain.VerifyAppLockedUseCase
import com.antsfamily.domain.model.ErrorType
import com.antsfamily.domain.model.UseCaseResult
import com.antsfamily.domain.model.toType
import com.antsfamily.naughtynotes.design.navigation.Home
import com.antsfamily.naughtynotes.design.navigation.INavigationManager
import com.antsfamily.naughtynotes.design.navigation.PinCodeVerification
import com.antsfamily.naughtynotes.presentation.util.toMinutesString
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val verifyAppLockedUseCase: VerifyAppLockedUseCase,
    private val getSecuritySettingsUseCase: GetSecuritySettingsUseCase,
    private val navigationManager: INavigationManager,
) : ViewModel() {

    private val _showAppLockSnackbarFlow = MutableSharedFlow<String>()
    val showAppLockSnackbarFlow: SharedFlow<String> = _showAppLockSnackbarFlow.asSharedFlow()

    private val _showErrorSnackbarFlow = MutableSharedFlow<ErrorType>()
    val showErrorSnackbarFlow: SharedFlow<ErrorType> = _showErrorSnackbarFlow.asSharedFlow()

    private val _showBiometricPromptFlow = MutableSharedFlow<Unit>()
    val showBiometricPromptFlow: SharedFlow<Unit> = _showBiometricPromptFlow.asSharedFlow()

    var isPinAvailable: Boolean = false

    init {
        verifyAppLocked()
    }

    fun onBiometricSucceed() {
        viewModelScope.launch {
            navigationManager.navigateTo(Home, popUpToTop = true)
        }
    }

    fun onBiometricFailed() {
        viewModelScope.launch {
            if (isPinAvailable) {
                navigationManager.navigateTo(PinCodeVerification, popUpToTop = true)
            } else {
                navigationManager.navigateTo(Home, popUpToTop = true)
            }
        }
    }

    private fun verifyAppLocked() = viewModelScope.launch {
        delay(SPLASH_SCREEN_ANIMATION_DURATION.toLong())
        when (val result = verifyAppLockedUseCase()) {
            is UseCaseResult.Success -> handleVerifyAppLockedSuccessResult(result.data)
            is UseCaseResult.Error -> handleVerifyAppLockedErrorResult(result.exception)
        }
    }

    private suspend fun handleVerifyAppLockedSuccessResult(result: Pair<Long, Boolean>) {
        val (remainTime, isLocked) = result
        if (isLocked) {
            handleAppIsLocked(remainTime)
        } else {
            getSecuritySettings()
        }
    }

    private suspend fun handleVerifyAppLockedErrorResult(e: Exception) {
        _showErrorSnackbarFlow.emit(e.toType())
    }

    private suspend fun handleAppIsLocked(remainTime: Long) {
        _showAppLockSnackbarFlow.emit(remainTime.toMinutesString())
    }

    private suspend fun getSecuritySettings() {
        getSecuritySettingsUseCase()
            .onError { error ->
                handleErrorPinResult(error)
            }
            .onSuccess { result ->
                handleSuccessPinResult(result)
            }
    }

    private suspend fun handleSuccessPinResult(result: GetSecuritySettingsUseCase.Result) {
        if (result.isBiometricsEnabled) {
            isPinAvailable = result.isPinEnabled
            _showBiometricPromptFlow.emit(Unit)
        } else if (result.isPinEnabled) {
            navigationManager.navigateTo(PinCodeVerification, popUpToTop = true)
        } else {
            navigationManager.navigateTo(Home, popUpToTop = true)
        }
    }

    private fun handleErrorPinResult(e: Exception) {
        Log.e(this::class.simpleName, e.message ?: e.toString())
    }
}
package com.antsfamily.naughtynotes.presentation.authentication

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antsfamily.domain.InvalidateAppLockTimeUseCase
import com.antsfamily.domain.SetAppLockTimeUseCase
import com.antsfamily.domain.VerifyPinCodeUseCase
import com.antsfamily.naughtynotes.design.navigation.Home
import com.antsfamily.naughtynotes.design.navigation.INavigationManager
import com.antsfamily.naughtynotes.presentation.authentication.model.AuthenticationErrorType
import com.antsfamily.naughtynotes.presentation.changepincode.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthenticationViewModel @Inject constructor(
    private val verifyPinCodeUseCase: VerifyPinCodeUseCase,
    private val setAppLockTimeUseCase: SetAppLockTimeUseCase,
    private val invalidateAppLockTimeUseCase: InvalidateAppLockTimeUseCase,
    private val navigationManager: INavigationManager,
) : ViewModel() {

    private val intents = MutableSharedFlow<AuthenticationIntent>()
    private val code = MutableStateFlow("")
    private val error = MutableStateFlow<AuthenticationErrorType?>(null)
    private val appLock = MutableStateFlow(false)
    private val submissionLoader = MutableStateFlow(false)

    private var attempts: Int = 0
    private var isLocked: Boolean = false

    val state: StateFlow<AuthenticationUiState> =
        combine(
            code,
            appLock,
            submissionLoader,
            error,
        ) { code, isLocked, isSubmitting, error ->
            if (isLocked) {
                AuthenticationUiState.Loaded.Locked(
                    code = code,
                    errorType = error,
                )
            } else if (isSubmitting) {
                AuthenticationUiState.Loaded.Submitting(
                    code = code,
                    errorType = error,
                )
            } else {
                AuthenticationUiState.Loaded.Idle(
                    code = code,
                    errorType = error,
                )
            }
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            AuthenticationUiState.Loading,
        )

    init {
        viewModelScope.launch {
            intents.collect { intent -> handleIntent(intent) }
        }
    }

    fun sendIntent(intent: AuthenticationIntent) {
        viewModelScope.launch {
            intents.emit(intent)
        }
    }

    private fun handleIntent(intent: AuthenticationIntent) = viewModelScope.launch {
        when (intent) {
            is AuthenticationIntent.ChangeCode -> updateCode(intent.code)
            is AuthenticationIntent.SubmitCode -> submitCode(intent.code)
        }
    }

    private suspend fun updateCode(updatedCode: String) {
        if (isLocked) return
        code.emit(updatedCode.take(Constants.PIN_CODE_MAX_DIGITS))
        error.emit(null)
        if (updatedCode.length == Constants.PIN_CODE_MAX_DIGITS) {
            submitCode(updatedCode)
        }
    }

    private fun submitCode(code: String) = viewModelScope.launch {
        submissionLoader.emit(true)
        val isCodeVerified = verifyPinCodeUseCase(code = code)
        if (isCodeVerified) {
            invalidateClockAndProceed()
        } else {
            handleErrorAttempt()
        }
        submissionLoader.emit(false)
    }

    private suspend fun invalidateClockAndProceed() {
        try {
            invalidateAppLockTimeUseCase()
        } catch (e: Exception) {
            Log.e(this::class.simpleName, e.message ?: e.toString())
        } finally {
            navigationManager.navigateTo(Home, popUpToTop = true)
        }
    }

    private suspend fun handleErrorAttempt() {
        attempts++

        val errorType = when (attempts) {
            1 -> AuthenticationErrorType.FIRST_ATTEMPT
            2 -> AuthenticationErrorType.SECOND_ATTEMPT
            3 -> AuthenticationErrorType.LAST_ATTEMPT
            else -> return
        }

        if (errorType == AuthenticationErrorType.LAST_ATTEMPT) {
            setAppLockTimeUseCase()
            appLock.emit(true)
        }

        error.emit(errorType)
    }
}
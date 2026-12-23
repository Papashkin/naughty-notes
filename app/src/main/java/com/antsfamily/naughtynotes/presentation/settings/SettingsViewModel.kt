package com.antsfamily.naughtynotes.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antsfamily.domain.ObserveSettingsUseCase
import com.antsfamily.domain.RemovePinCodeUseCase
import com.antsfamily.domain.SetBiometricsEnabledUseCase
import com.antsfamily.domain.SetDarkThemeUseCase
import com.antsfamily.domain.model.toType
import com.antsfamily.naughtynotes.core.biometrics.AppBiometricManager
import com.antsfamily.naughtynotes.design.navigation.ChangeExistingPinCode
import com.antsfamily.naughtynotes.design.navigation.INavigationManager
import com.antsfamily.naughtynotes.design.navigation.Stats
import com.antsfamily.naughtynotes.ui.theme.AppThemeSwitcher
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

@HiltViewModel
class SettingsViewModel @Inject constructor(
    observeSettingsUseCase: ObserveSettingsUseCase,
    appBiometricManager: AppBiometricManager,
    private val removePinCodeUseCase: RemovePinCodeUseCase,
    private val setDarkThemeUseCase: SetDarkThemeUseCase,
    private val setBiometricsEnabledUseCase: SetBiometricsEnabledUseCase,
    private val themeSwitcher: AppThemeSwitcher,
    private val navigationManager: INavigationManager,
) : ViewModel() {

    private val intents = MutableSharedFlow<SettingsIntent>()
    private val setPinCodeDialogVisibility = MutableStateFlow<Boolean>(false)
    private val isBiometricsAvailable = appBiometricManager.isAvailable()

    private val _promptBiometricEvent = MutableSharedFlow<Unit>()
    val promptBiometricEvent: SharedFlow<Unit> = _promptBiometricEvent.asSharedFlow()

    val state: StateFlow<SettingsUiState> =
        combine(
            observeSettingsUseCase(),
            setPinCodeDialogVisibility,
        ) { settings, isPinCodeDialogVisible ->
            if (isPinCodeDialogVisible) {
                SettingsUiState.Loaded.PinCodeDialog(
                    isPinEnabled = settings.preferences.isPinCodeSet,
                    isBiometricsEnabled = settings.preferences.isBiometricsSet,
                    isBiometricsAvailable = isBiometricsAvailable,
                    isDarkMode = settings.preferences.isDarkMode,
                    appVersion = settings.appVersion,
                )
            } else {
                SettingsUiState.Loaded.Content(
                    isPinEnabled = settings.preferences.isPinCodeSet,
                    isBiometricsEnabled = settings.preferences.isBiometricsSet,
                    isBiometricsAvailable = isBiometricsAvailable,
                    isDarkMode = settings.preferences.isDarkMode,
                    appVersion = settings.appVersion,
                )
            }
        }.retryWhen { _, attempt ->
            // Retry only when appropriate
            if (attempt < 3) {
                delay(1.seconds)
                true
            } else {
                false
            }
        }.catch {
            SettingsUiState.Error(it.toType())
        }.stateIn(
            viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SettingsUiState.Loading,
        )

    init {
        viewModelScope.launch {
            intents.collect { intent -> handleIntent(intent) }
        }
    }

    fun sendIntent(intent: SettingsIntent) {
        viewModelScope.launch {
            intents.emit(intent)
        }
    }

    private fun handleIntent(intent: SettingsIntent) = viewModelScope.launch {
        when (intent) {
            is SettingsIntent.OpenStatistics -> navigateToStatistics()
            is SettingsIntent.ChangePin -> navigateToChangePin()
            is SettingsIntent.SwitchTheme -> onThemeChanged(intent.isDarkMode)
            is SettingsIntent.ChangePinCode -> onPinChanged(intent.isEnabled)
            is SettingsIntent.HidePinCodeDialog -> setPinCodeDialogVisibility.emit(false)
            is SettingsIntent.PromptEnableBiometrics -> {
                _promptBiometricEvent.emit(Unit)
            }

            is SettingsIntent.SetBiometrics -> onBiometricsSet(intent.isEnabled)
            is SettingsIntent.NavigateBack -> {
                navigationManager.navigateBack()
            }
        }
    }

    private suspend fun navigateToStatistics() {
        navigationManager.navigateTo(Stats, launchSingleTop = true, inclusive = true)
    }

    private suspend fun navigateToChangePin() {
        navigationManager.navigateTo(ChangeExistingPinCode)
    }

    private suspend fun onThemeChanged(isDarkMode: Boolean) {
        setDarkThemeUseCase(isDarkMode)
        themeSwitcher.setAppTheme(isDarkMode)
    }

    private suspend fun onPinChanged(isEnabled: Boolean) {
        if (!isEnabled) {
            try {
                removePinCodeUseCase()
                setBiometricsEnabledUseCase(false)
            } catch (_: Exception) {
                // Handle error
                return
            }
        }
        setPinCodeDialogVisibility.emit(isEnabled)
    }

    private fun onBiometricsSet(isEnabled: Boolean) {
        setBiometricsEnabledUseCase(isEnabled)
    }

}
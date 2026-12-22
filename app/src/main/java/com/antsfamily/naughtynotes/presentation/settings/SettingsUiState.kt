package com.antsfamily.naughtynotes.presentation.settings

import com.antsfamily.domain.model.ErrorType

sealed class SettingsUiState {

    data object Loading : SettingsUiState()

    data class Error(val type: ErrorType) : SettingsUiState()

    sealed class Loaded : SettingsUiState() {
        abstract val isDarkMode: Boolean
        abstract val appVersion: String?
        abstract val isPinEnabled: Boolean
        abstract val isBiometricsEnabled: Boolean
        abstract val isBiometricsAvailable: Boolean

        data class Content(
            override val isPinEnabled: Boolean,
            override val isBiometricsEnabled: Boolean,
            override val isBiometricsAvailable: Boolean,
            override val isDarkMode: Boolean,
            override val appVersion: String?,
        ) : Loaded()

        data class PinCodeDialog(
            override val isPinEnabled: Boolean,
            override val isBiometricsEnabled: Boolean,
            override val isBiometricsAvailable: Boolean,
            override val isDarkMode: Boolean,
            override val appVersion: String?,
        ) : Loaded()
    }
}

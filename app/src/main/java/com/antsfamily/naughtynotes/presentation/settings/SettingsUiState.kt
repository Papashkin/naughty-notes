package com.antsfamily.naughtynotes.presentation.settings

import com.antsfamily.domain.model.ErrorType

sealed class SettingsUiState {

    data object Loading : SettingsUiState()

    data class Error(val type: ErrorType) : SettingsUiState()

    sealed class Loaded : SettingsUiState() {
        abstract val isAppProtected: Boolean
        abstract val isDarkMode: Boolean
        abstract val appVersion: String?

        data class Content(
            override val isAppProtected: Boolean,
            override val isDarkMode: Boolean,
            override val appVersion: String?,
        ) : Loaded()

        data class PinCodeDialog(
            override val isAppProtected: Boolean,
            override val isDarkMode: Boolean,
            override val appVersion: String?,
        ) : Loaded()
    }
}
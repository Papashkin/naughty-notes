package com.antsfamily.naughtynotes.presentation.settings

sealed class SettingsIntent {
    data object OpenStatistics : SettingsIntent()
    data class ChangePinCode(val isEnabled: Boolean) : SettingsIntent()
    data object ChangePin : SettingsIntent()
    data class SwitchTheme(val isDarkMode: Boolean) : SettingsIntent()
    data object HidePinCodeDialog : SettingsIntent()
    data object PromptEnableBiometrics : SettingsIntent()
    data class SetBiometrics(val isEnabled: Boolean) : SettingsIntent()
    data object NavigateBack : SettingsIntent()
}
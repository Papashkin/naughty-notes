package com.antsfamily.domain.model

data class SettingsModel(
    val preferences: SettingsPreferencesModel,
    val appVersion: String?
)

data class SettingsPreferencesModel(
    val isPinCodeSet: Boolean,
    val isBiometricsSet: Boolean,
    val isDarkMode: Boolean,
)
package com.antsfamily.domain.repository

import com.antsfamily.domain.model.SettingsModel
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeSettings(): Flow<SettingsModel>
    fun setPinCode(code: String)
    fun removePinCode()
    fun isPinCodeSet(): Boolean
    fun verifyPinCode(code: String): Boolean
    fun getIsDarkMode(): Boolean
    fun setIsDarkMode(isDarkMode: Boolean)
    fun invalidateLockTimestamp()
    fun setLockTimestamp(timestamp: Long)
    fun getLockTimestamp(): Long
    fun getAppVersion(): String?

    fun setIsBiometricsEnabled(isEnabled: Boolean)
    fun getIsBiometricsEnabled(): Boolean
}
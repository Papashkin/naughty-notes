package com.antsfamily.naughtynotes.core.biometrics

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import javax.inject.Inject

class AppBiometricManager @Inject constructor(
    context: Context,
) {

    private val manager: BiometricManager =
        BiometricManager.from(context)

    fun isAvailable(): Boolean {
        return manager.canAuthenticate(
            BIOMETRIC_STRONG or DEVICE_CREDENTIAL
        ) == BiometricManager.BIOMETRIC_SUCCESS

    }
}
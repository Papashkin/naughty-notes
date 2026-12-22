package com.antsfamily.domain

import com.antsfamily.domain.model.UseCaseResult
import com.antsfamily.domain.repository.SettingsRepository
import com.antsfamily.naughtynotes.core.biometrics.AppBiometricManager
import javax.inject.Inject

class GetSecuritySettingsUseCase @Inject constructor(
    private val repository: SettingsRepository,
    private val appBiometricManager: AppBiometricManager,
) {

    data class Result(
        val isPinEnabled: Boolean,
        val isBiometricsAvailable: Boolean,
        val isBiometricsEnabled: Boolean,
    )

    operator fun invoke(): UseCaseResult<Result> = try {
        val isPinEnabled = repository.isPinCodeSet()
        val isBiometricsEnabled = repository.getIsBiometricsEnabled()

        val result = Result(
            isPinEnabled = isPinEnabled,
            isBiometricsAvailable = appBiometricManager.isAvailable(),
            isBiometricsEnabled = isBiometricsEnabled,
        )

        UseCaseResult.Success(result)
    } catch (e: Exception) {
        UseCaseResult.Error(e)
    }
}
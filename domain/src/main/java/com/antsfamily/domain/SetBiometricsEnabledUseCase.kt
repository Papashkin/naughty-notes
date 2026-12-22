package com.antsfamily.domain

import com.antsfamily.domain.repository.SettingsRepository
import javax.inject.Inject

class SetBiometricsEnabledUseCase @Inject constructor(
    private val repository: SettingsRepository,
) {

    operator fun invoke(isEnabled: Boolean) =
        repository.setIsBiometricsEnabled(isEnabled)
}
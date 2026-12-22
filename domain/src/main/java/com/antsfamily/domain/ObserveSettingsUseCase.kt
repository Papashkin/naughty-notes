package com.antsfamily.domain

import com.antsfamily.domain.model.SettingsModel
import com.antsfamily.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveSettingsUseCase @Inject constructor(
    private val repository: SettingsRepository
) {

    operator fun invoke(): Flow<SettingsModel> =
        repository.observeSettings()

}
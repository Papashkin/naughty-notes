package com.antsfamily.naughtynotes.presentation.changepincode

import com.antsfamily.naughtynotes.presentation.changepincode.model.ChangePinCodeStep

sealed class ChangeExistingPinCodeIntent {
    data class ProceedButtonClick(
        val code: String,
        val step: ChangePinCodeStep,
    ) : ChangeExistingPinCodeIntent()

    data object NavigateBack : ChangeExistingPinCodeIntent()

    data class ChangeCode(val code: String) : ChangeExistingPinCodeIntent()
}
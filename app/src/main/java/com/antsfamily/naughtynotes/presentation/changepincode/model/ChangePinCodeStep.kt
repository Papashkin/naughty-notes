package com.antsfamily.naughtynotes.presentation.changepincode.model

sealed class ChangePinCodeStep {
    data object ExistedCode : ChangePinCodeStep()
    data object NewCode : ChangePinCodeStep()
    data class RepeatNewCode(val code: String) : ChangePinCodeStep()
}

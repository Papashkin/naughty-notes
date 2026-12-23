package com.antsfamily.naughtynotes.presentation.changepincode

import com.antsfamily.naughtynotes.presentation.changepincode.model.ChangePinErrorType

sealed class ChangeExistingPinCodeUiState {
    data object Loading: ChangeExistingPinCodeUiState()

    sealed class Loaded: ChangeExistingPinCodeUiState() {
        abstract val pinCode: String
        abstract val errorType: ChangePinErrorType?

        data class ExistedCode(
            override val pinCode: String,
            override val errorType: ChangePinErrorType? = null,
        ): Loaded()

        data class NewCode(
            override val pinCode: String,
            override val errorType: ChangePinErrorType? = null,
        ): Loaded()

        data class RepeatNewCode(
            override val pinCode: String,
            override val errorType: ChangePinErrorType? = null,
            val newCode: String,
        ): Loaded()

    }
}


package com.antsfamily.naughtynotes.presentation.authentication

import com.antsfamily.naughtynotes.presentation.authentication.model.AuthenticationErrorType

sealed class AuthenticationUiState {

    data object Loading: AuthenticationUiState()

    sealed class Loaded : AuthenticationUiState() {
        abstract val code: String
        abstract val errorType: AuthenticationErrorType?

        data class Idle(
            override val code: String,
            override val errorType: AuthenticationErrorType?,
        ) : Loaded()

        data class Locked(
            override val code: String,
            override val errorType: AuthenticationErrorType?,
        ) : Loaded()

        data class Submitting(
            override val code: String,
            override val errorType: AuthenticationErrorType?,
        ) : Loaded()
    }

}

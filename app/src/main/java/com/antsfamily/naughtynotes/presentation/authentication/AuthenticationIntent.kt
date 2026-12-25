package com.antsfamily.naughtynotes.presentation.authentication

sealed class AuthenticationIntent {
    data class ChangeCode(val code: String) : AuthenticationIntent()

    data class SubmitCode(val code: String) : AuthenticationIntent()
}
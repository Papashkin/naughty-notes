package com.antsfamily.domain.model

sealed class UseCaseResult<out T> {
    data class Success<T>(val data: T) : UseCaseResult<T>()
    data class Error(val exception: Exception) : UseCaseResult<Nothing>()

    inline fun onSuccess(block: (T) -> Unit): UseCaseResult<T> {
        if (this is Success) block(data)
        return this
    }

    inline fun onError(block: (Exception) -> Unit): UseCaseResult<T> {
        if (this is Error) block(exception)
        return this
    }
}

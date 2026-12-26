package com.antsfamily.naughtynotes.presentation.notification

import com.antsfamily.domain.model.ErrorType
import java.util.UUID
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

sealed class NotificationType {
    abstract val duration: Duration

    data class ToManyAttempts(
        val remainingTime: Long,
        override val duration: Duration = 5.seconds,
    ) : NotificationType()

    data class Error(
        val type: ErrorType,
        override val duration: Duration = 3.seconds,
    ) : NotificationType()

    data class NoteDeleted(
        override val duration: Duration = 5.seconds,
    ) : NotificationType()
}

data class AppNotification(
    val id: String = UUID.randomUUID().toString(),
    val type: NotificationType,
    val onAction: (() -> Unit)? = null,
)
package com.antsfamily.naughtynotes.presentation.notification

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

interface IAppNotificationManager {
    val currentNotification: StateFlow<AppNotification?>

    suspend fun showNotification(notification: AppNotification)

    suspend fun showNotification(
        type: NotificationType,
        actionText: String? = null,
        onAction: (() -> Unit)? = null,
    )

    fun dismiss()
}

@Singleton
class AppNotificationManagerImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : IAppNotificationManager {

    private val _currentNotification = MutableStateFlow<AppNotification?>(null)
    override val currentNotification: StateFlow<AppNotification?> = _currentNotification.asStateFlow()

    private var dismissJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    override suspend fun showNotification(notification: AppNotification) {
        dismissJob?.cancel()
        _currentNotification.value = notification

        dismissJob = scope.launch {
            delay(notification.type.duration)
            if (_currentNotification.value?.id == notification.id) {
                _currentNotification.value = null
            }
        }
    }

    override suspend fun showNotification(
        type: NotificationType,
        actionText: String?,
        onAction: (() -> Unit)?,
    ) {
        showNotification(
            AppNotification(
                type = type,
                actionText = actionText,
                onAction = onAction,
            )
        )
    }

    override fun dismiss() {
        dismissJob?.cancel()
        _currentNotification.value = null
    }
}
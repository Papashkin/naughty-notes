package com.antsfamily.naughtynotes.presentation.notification

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    val notificationManager: IAppNotificationManager,
) : ViewModel()

@Composable
fun NotificationHelper(
    modifier: Modifier = Modifier,
    viewModel: NotificationViewModel = hiltViewModel(),
) {
    val notificationState by viewModel.notificationManager.currentNotification.collectAsStateWithLifecycle()

    AppNotificationBanner(
        notification = notificationState,
        onDismiss = { viewModel.notificationManager.dismiss() },
        modifier = modifier,
    )
}

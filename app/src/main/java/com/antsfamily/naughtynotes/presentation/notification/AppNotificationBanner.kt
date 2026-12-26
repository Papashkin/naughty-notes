package com.antsfamily.naughtynotes.presentation.notification

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.antsfamily.naughtynotes.R
import com.antsfamily.naughtynotes.presentation.util.toMinutesString
import com.antsfamily.naughtynotes.presentation.util.toStringId
import com.antsfamily.naughtynotes.ui.theme.Padding

@Composable
fun AppNotificationBanner(
    notification: AppNotification?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = notification != null,
        enter = slideInVertically(
            initialOffsetY = { -it },
            animationSpec = tween(350, easing = FastOutSlowInEasing)
        ) + fadeIn(tween(250)),
        exit = slideOutVertically(
            targetOffsetY = { -it },
            animationSpec = tween(300, easing = FastOutSlowInEasing)
        ) + fadeOut(tween(200)),
        modifier = modifier
    ) {
        notification?.let { item ->
            val (containerColor, contentColor, iconRes) = when (item.type) {
                is NotificationType.ToManyAttempts -> Triple(
                    MaterialTheme.colorScheme.primaryContainer,
                    MaterialTheme.colorScheme.onPrimaryContainer,
                    R.drawable.ic_info,
                )

                is NotificationType.Error -> Triple(
                    MaterialTheme.colorScheme.errorContainer,
                    MaterialTheme.colorScheme.onErrorContainer,
                    R.drawable.ic_error,
                )

                is NotificationType.NoteDeleted -> Triple(
                    MaterialTheme.colorScheme.secondaryContainer,
                    MaterialTheme.colorScheme.onSecondaryContainer,
                    R.drawable.ic_check,
                )
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = Padding.medium, vertical = Padding.small)
                    .clip(MaterialTheme.shapes.medium)
                    .clickable { onDismiss() },
                color = containerColor,
                contentColor = contentColor,
                shadowElevation = 8.dp,
                shape = MaterialTheme.shapes.medium,
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = Padding.medium,
                        vertical = Padding.regular
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Padding.small),
                ) {
                    Icon(
                        imageVector = ImageVector.vectorResource(iconRes),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                    )
                    Text(
                        text =
                            when (val type = item.type) {
                                is NotificationType.Error -> stringResource(type.type.toStringId())
                                is NotificationType.ToManyAttempts -> stringResource(
                                    R.string.splash_screen_too_many_incorrect_attempts,
                                    type.remainingTime.toMinutesString(),
                                )
                                is NotificationType.NoteDeleted -> stringResource(R.string.all_notes_screen_snackbar_note_deleted)
                            },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f),
                    )

                    // UNDO / ACTION BUTTON
                    val actionTitle = resolveActionTitle(item.type)
                    if ( actionTitle != null && item.onAction != null) {
                        TextButton(
                            onClick = {
                                item.onAction.invoke()
                                onDismiss()
                            }
                        ) {
                            Text(
                                text = actionTitle,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = contentColor,
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Dismiss",
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { onDismiss() },
                    )
                }
            }
        }
    }
}

@Composable
private fun resolveActionTitle(
    notificationType: NotificationType
): String? =
    when (notificationType) {
        is NotificationType.Error -> null
        is NotificationType.NoteDeleted -> stringResource(R.string.all_notes_screen_snackbar_undo)
        is NotificationType.ToManyAttempts -> null
    }
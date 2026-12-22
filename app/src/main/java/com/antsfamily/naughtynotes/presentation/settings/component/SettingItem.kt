package com.antsfamily.naughtynotes.presentation.settings.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import com.antsfamily.naughtynotes.presentation.util.debouncedClickable
import com.antsfamily.naughtynotes.ui.theme.Padding

@Composable
fun SettingItem(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onItemClick: (() -> Unit)? = null,
    trailingContent: @Composable () -> Unit,
) {
    ListItem(
        modifier = modifier
            .padding(vertical = Padding.x_small)
            .clip(shape = MaterialTheme.shapes.medium)
            .debouncedClickable {
                onItemClick?.invoke()
            },
        colors = ListItemDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        headlineContent = {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        leadingContent = {
            Icon(
                imageVector = icon,
                contentDescription = title,
            )
        },
        trailingContent = trailingContent,
    )
}

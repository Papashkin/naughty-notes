package com.antsfamily.naughtynotes.presentation.allnotes.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antsfamily.domain.model.NoteModel
import com.antsfamily.naughtynotes.R
import com.antsfamily.naughtynotes.presentation.allnotes.AllNotesIntent
import com.antsfamily.naughtynotes.presentation.util.PREVIEW_NOTES
import com.antsfamily.naughtynotes.presentation.util.debouncedClickable
import com.antsfamily.naughtynotes.presentation.util.toDescriptionStringId
import com.antsfamily.naughtynotes.presentation.util.toStringId
import com.antsfamily.naughtynotes.ui.theme.FontSize
import com.antsfamily.naughtynotes.ui.theme.Padding
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun NoteDetailsCard(
    note: NoteModel,
    modifier: Modifier = Modifier,
    onIntent: (AllNotesIntent.NoteCardIntent) -> Unit,
) {
    val (menuExpanded, setMenuExpanded) = remember { mutableStateOf(false) }

    Card(
        modifier =
            modifier
                .heightIn(min = 120.dp)
                .background(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium
                ),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(Padding.regular),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {

                Text(
                    text = DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)
                        .format(note.date),
                    fontSize = FontSize.Caption,
                )
                Box {
                    Icon(
                        modifier = Modifier.debouncedClickable { setMenuExpanded(true) },
                        imageVector = ImageVector.vectorResource(R.drawable.ic_menu),
                        contentDescription = "More",
                    )

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { setMenuExpanded(false) }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.all_notes_screen_menu_edit)) },
                            onClick = {
                                setMenuExpanded(false)
                                onIntent.invoke(AllNotesIntent.NoteCardIntent.EditNote(note))
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.all_notes_screen_menu_delete)) },
                            onClick = {
                                setMenuExpanded(false)
                                onIntent.invoke(AllNotesIntent.NoteCardIntent.DeleteNote(note))
                            }
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(Padding.medium),
            )

            Text(
                text = "Type(s) of practice",
                color = MaterialTheme.colorScheme.outline,
                fontSize = FontSize.Caption,
            )

            Spacer(
                modifier = Modifier.height(Padding.x_small),
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(Padding.small),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    modifier = Modifier.size(18.dp),
                    imageVector = ImageVector.vectorResource(R.drawable.ic_heart_filled),
                    contentDescription = "activities",
                    tint = MaterialTheme.colorScheme.primary
                )

                Text(
                    modifier = Modifier.weight(1f),
                    text = note.types.joinToString(separator = ", ").lowercase(),
                    fontSize = FontSize.Body1,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Text(
                    text = "${note.experienceRate.toInt()}/5",
                    fontSize = FontSize.Body1,
                )
            }

            Spacer(
                modifier = Modifier.height(Padding.medium)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(Padding.small),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    modifier = Modifier.size(18.dp),
                    imageVector = ImageVector.vectorResource(R.drawable.ic_location_wave),
                    contentDescription = "location",
                    tint = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = stringResource(note.location.toStringId()),
                    fontSize = FontSize.Body1,
                )
            }

            Spacer(
                modifier = Modifier.height(Padding.medium)
            )

            Text(
                text = "Comments",
                color = MaterialTheme.colorScheme.outline,
                fontSize = FontSize.Caption,
            )

            Text(
                text = note.personalNote.ifEmpty {
                    stringResource(note.types.first().toDescriptionStringId())
                },
                fontSize = FontSize.Body2,
            )
        }
    }
}

@Preview
@Composable
private fun NoteCardExtendedPreview() {
    Column(
        verticalArrangement = Arrangement.spacedBy(Padding.small)
    ) {
        PREVIEW_NOTES.forEach { note ->
            NoteDetailsCard(
                note = note,
                onIntent = {},
            )
        }
    }
}
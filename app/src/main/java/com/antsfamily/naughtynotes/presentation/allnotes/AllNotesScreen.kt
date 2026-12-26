package com.antsfamily.naughtynotes.presentation.allnotes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.antsfamily.domain.model.ErrorType
import com.antsfamily.domain.model.NoteModel
import com.antsfamily.naughtynotes.R
import com.antsfamily.naughtynotes.presentation.allnotes.view.NoteDetailsCard
import com.antsfamily.naughtynotes.presentation.common.FullScreenError
import com.antsfamily.naughtynotes.presentation.common.FullScreenLoading
import com.antsfamily.naughtynotes.presentation.home.TopBar
import com.antsfamily.naughtynotes.presentation.util.PREVIEW_NOTES
import com.antsfamily.naughtynotes.presentation.util.formatToString
import com.antsfamily.naughtynotes.ui.theme.Padding
import java.time.LocalDate
import java.time.Month

@Composable
fun AllNotesScreen(
    epoch: Long,
    viewModel: AllNotesViewModel = hiltViewModel<AllNotesViewModel, AllNotesViewModel.Factory> {
        it.create(epoch)
    },
) {
    val date: LocalDate = rememberSaveable { LocalDate.ofEpochDay(epoch) }
    val state = viewModel.state.collectAsStateWithLifecycle()

    AllNotesScreen(
        state = state.value,
        date = date,
        onIntentReceived = viewModel::sendIntent,
    )
}

@Composable
private fun AllNotesScreen(
    state: AllNotesUiState,
    date: LocalDate,
    onIntentReceived: (AllNotesIntent) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .background(color = MaterialTheme.colorScheme.surface),
    ) {
        TopBar(
            title = stringResource(R.string.all_notes_screen_title),
            onNavigationBack = {
                onIntentReceived(AllNotesIntent.NavigateBack)
            },
            actions = {
                IconButton(
                    modifier = Modifier.background(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(bottomStart = 20.dp, topStart = 20.dp)
                    ),
                    onClick = { onIntentReceived(AllNotesIntent.AddNote) }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.all_notes_screen_icon_add)
                    )
                }
            }
        )

        Text(
            modifier = Modifier.padding(start = Padding.huge),
            style = MaterialTheme.typography.bodyMedium,
            text = stringResource(
                R.string.all_notes_screen_subtitle,
                date.formatToString()
            )
        )

        when (state) {
            is AllNotesUiState.Loading -> FullScreenLoading()
            is AllNotesUiState.EmptyContent -> AllNotesScreen_Empty()
            is AllNotesUiState.Error -> FullScreenError(type = state.type)
            is AllNotesUiState.Content -> AllNotesScreen_Content(
                notes = state.notes,
                onIntentReceived = onIntentReceived,
            )
        }
    }
}

@Composable
private fun AllNotesScreen_Empty() {
    Row(
        modifier = Modifier
            .fillMaxHeight()
            .background(color = MaterialTheme.colorScheme.surface),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                modifier = Modifier.size(32.dp),
                imageVector = ImageVector.vectorResource(R.drawable.ic_question),
                contentDescription = stringResource(R.string.all_notes_screen_icon_no_notes),
                tint = MaterialTheme.colorScheme.onSurface
            )
            Text(
                modifier = Modifier.padding(top = Padding.medium),
                text = stringResource(R.string.all_notes_screen_empty),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun AllNotesScreen_Content(
    notes: List<NoteModel>,
    modifier: Modifier = Modifier,
    onIntentReceived: (AllNotesIntent) -> Unit,
) {
    LazyColumn(
        modifier = modifier.padding(Padding.regular),
        verticalArrangement = Arrangement.spacedBy(Padding.regular),
    ) {
        items(notes, key = { it.id }) { note ->
            NoteDetailsCard(
                note = note,
                onIntent = {
                    onIntentReceived(it)
                },
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun AllNotesPreview_Loading() {
    AllNotesScreen(
        state = AllNotesUiState.Loading,
        date = LocalDate.of(2025, Month.JULY, 12),
    ) { }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun AllNotesPreview_Error() {
    AllNotesScreen(
        state = AllNotesUiState.Error(ErrorType.COMMON),
        date = LocalDate.of(2025, Month.JULY, 12),
    ) { }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun AllNotesPreview_Empty() {
    AllNotesScreen(
        state = AllNotesUiState.EmptyContent,
        date = LocalDate.of(2025, Month.JULY, 12),
    ) { }
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun AllNotesPreview_Content() {
    AllNotesScreen(
        state = AllNotesUiState.Content(
            notes = PREVIEW_NOTES,
        ),
        date = LocalDate.of(2025, Month.JULY, 12),
    ) { }
}


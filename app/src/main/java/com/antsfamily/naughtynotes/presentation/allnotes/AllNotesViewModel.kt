package com.antsfamily.naughtynotes.presentation.allnotes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antsfamily.domain.AddNoteUseCase
import com.antsfamily.domain.DeleteNoteUseCase
import com.antsfamily.domain.GetNotesByDateUseCase
import com.antsfamily.domain.ObserveNotesByDateUseCase
import com.antsfamily.domain.model.NoteModel
import com.antsfamily.domain.model.toType
import com.antsfamily.domain.repository.NoteRepository
import com.antsfamily.naughtynotes.design.navigation.INavigationManager
import com.antsfamily.naughtynotes.design.navigation.NoteForm
import com.antsfamily.naughtynotes.presentation.authentication.AuthenticationIntent
import com.antsfamily.naughtynotes.presentation.notification.IAppNotificationManager
import com.antsfamily.naughtynotes.presentation.notification.NotificationType
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel(assistedFactory = AllNotesViewModel.Factory::class)
class AllNotesViewModel @AssistedInject constructor(
    observeNotesByDateUseCase: ObserveNotesByDateUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase,
    private val addNoteUseCase: AddNoteUseCase,
    private val navigationManager: INavigationManager,
    private val notificationManager: IAppNotificationManager,
    @Assisted("epoch") private val epoch: Long,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(
            @Assisted("epoch") epoch: Long,
        ): AllNotesViewModel
    }

    private val dateEpochFlow = MutableStateFlow(epoch)
    private val intents = MutableSharedFlow<AllNotesIntent>()

    private var noteToDelete: NoteModel? = null

    val state: StateFlow<AllNotesUiState> =
        dateEpochFlow
            .flatMapLatest { dateEpoch ->
                observeNotesByDateUseCase(date = LocalDate.ofEpochDay(dateEpoch))
            }.map { notes ->
                if (notes.isEmpty()) {
                    AllNotesUiState.EmptyContent
                } else {
                    AllNotesUiState.Content(notes)
                }
            }.stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                AllNotesUiState.Loading,
            )


    init {
        viewModelScope.launch {
            intents.collect { intent -> handleIntent(intent) }
        }
    }

    fun sendIntent(intent: AllNotesIntent) {
        viewModelScope.launch {
            intents.emit(intent)
        }
    }

    private fun handleIntent(intent: AllNotesIntent) = viewModelScope.launch {
        when (intent) {
            is AllNotesIntent.AddNote -> viewModelScope.launch {
                navigationManager.navigateTo(
                    destination = NoteForm(epoch, null),
                    launchSingleTop = true,
                )
            }

            is AllNotesIntent.BringDeletedNoteBack -> onDeletedNoteBringBack()
            is AllNotesIntent.NoteSuccessfullyDeleted -> onDeleteNoteSucceeded()
            is AllNotesIntent.NavigateBack -> viewModelScope.launch {
                navigationManager.navigateBack()
            }

            is AllNotesIntent.NoteCardIntent.DeleteNote -> onDeleteNote(intent.note)
            is AllNotesIntent.NoteCardIntent.EditNote -> viewModelScope.launch {
                navigationManager.navigateTo(
                    destination = NoteForm(epoch, intent.note.id),
                    launchSingleTop = true,
                )
            }
        }
    }

    private fun onDeleteNote(note: NoteModel) = viewModelScope.launch {
        noteToDelete = note
        deleteNoteUseCase(note)

        notificationManager.showNotification(
            type = NotificationType.NoteDeleted(),
            onAction = { onDeletedNoteBringBack() },
        )
    }

    private fun onDeletedNoteBringBack() = viewModelScope.launch {
        noteToDelete?.let { note ->
            addNoteUseCase(note)
        }
        noteToDelete = null
        notificationManager.dismiss()
    }

    private fun onDeleteNoteSucceeded() {
        noteToDelete = null
    }
}
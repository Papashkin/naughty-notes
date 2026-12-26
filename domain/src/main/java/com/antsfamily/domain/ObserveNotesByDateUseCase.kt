package com.antsfamily.domain

import com.antsfamily.domain.model.NoteModel
import com.antsfamily.domain.repository.NoteRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.time.LocalDate
import javax.inject.Inject

class ObserveNotesByDateUseCase @Inject constructor(
    private val repository: NoteRepository
) {

    operator fun invoke(date: LocalDate): Flow<List<NoteModel>> =
        repository.subscribeToNotesOnDate(date)

}
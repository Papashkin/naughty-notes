package com.antsfamily.domain.repository

import com.antsfamily.domain.model.NoteModel
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface NoteRepository {
    fun notes(): Flow<List<NoteModel>>
    suspend fun subscribeToNotesOnDate(date: LocalDate): Flow<List<NoteModel>>
    suspend fun getAllNotes(): List<NoteModel>
    suspend fun getNotesByMonthAndYear(month: Int, year: Int): List<NoteModel>
    suspend fun getNotesByDate(date: LocalDate): List<NoteModel>
    suspend fun getNoteById(id: Int): NoteModel?
    suspend fun deleteNote(note: NoteModel)
    suspend fun addNote(note: NoteModel)
    suspend fun updateNote(note: NoteModel)
}
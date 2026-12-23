package com.antsfamily.naughtynotes.presentation.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antsfamily.domain.GetNotesByDateUseCase
import com.antsfamily.domain.ObserveNotesUseCase
import com.antsfamily.domain.model.toType
import com.antsfamily.naughtynotes.design.navigation.AllNotes
import com.antsfamily.naughtynotes.design.navigation.INavigationManager
import com.antsfamily.naughtynotes.design.navigation.NoteForm
import com.antsfamily.naughtynotes.design.navigation.Settings
import com.antsfamily.naughtynotes.presentation.home.model.HomeNoteCardModel
import com.antsfamily.naughtynotes.presentation.noteform.model.ExperienceType
import com.kizitonwose.calendar.core.yearMonth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import kotlin.math.abs
import kotlin.time.Duration.Companion.milliseconds

private object Constants {
    val currentMonth: YearMonth = YearMonth.now()
    val currentDay: LocalDate = LocalDate.now()
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    observeNotesUseCase: ObserveNotesUseCase,
    private val getNotesByDateUseCase: GetNotesByDateUseCase,
    private val navigationManager: INavigationManager,
) : ViewModel() {

    private val selectedMonth = MutableStateFlow(Constants.currentMonth)

    private var isClickEnabled: Boolean = true

    val state: StateFlow<HomeUiState> =
        combine(
            observeNotesUseCase(),
            selectedMonth,
        ) { notes, month ->
            val recentActivities = notes
                .sortedBy { it.date }
                .takeLast(3)
                .sortedByDescending { it.date }
                .map {
                    HomeNoteCardModel(
                        date = it.date,
                        types = it.types,
                        experienceType = ExperienceType.getTypeByValue(it.experienceRate),
                    )
                }

            val lastNoteDate = notes.maxByOrNull { it.date }?.date ?: Constants.currentDay
            val daysSinceLastNote = ChronoUnit
                .DAYS
                .between(lastNoteDate, Constants.currentDay)
                .toInt()

            val datesWithNotes = notes
                .filter { note -> note.date.yearMonth == month }
                .mapTo(hashSetOf()) { it.date }

            HomeUiState.Content(
                yearMonth = month,
                isCurrentMonth = Constants.currentMonth == month,
                datesWithNotes = datesWithNotes,
                daysSinceLastNote = abs(daysSinceLastNote),
                recentActivities = recentActivities
            )

        }.catch {
            Log.wtf(
                this@HomeViewModel::class.java.name,
                "Something's happened while reading notes: $it"
            )
            HomeUiState.Error(it.toType())
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            HomeUiState.Loading,
        )

    fun handleIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.ChangeMonth -> viewModelScope.launch {
                selectedMonth.emit(intent.yearMonth)
            }

            is HomeIntent.SelectDay -> {
                onDayClick(intent.date)
            }

            is HomeIntent.OpenSettings -> viewModelScope.launch {
                navigationManager.navigateTo(Settings)
            }

            is HomeIntent.ShowToday -> viewModelScope.launch {
                selectedMonth.emit(Constants.currentMonth)
            }
        }
    }

    private fun onDayClick(date: LocalDate) =
        viewModelScope.launch {
            if (date.isAfter(Constants.currentDay) || !isClickEnabled) return@launch

            isClickEnabled = false
            val selectedDay = date.toEpochDay()
            val notes = getNotesByDateUseCase(date)

            if (notes.isEmpty()) {
                navigationManager.navigateTo(
                    destination = NoteForm(selectedDay, null),
                    launchSingleTop = true,
                )
            } else {
                navigationManager.navigateTo(
                    destination = AllNotes(selectedDay),
                    launchSingleTop = true,
                )
            }
            delay(200.milliseconds)
            isClickEnabled = true
        }
}
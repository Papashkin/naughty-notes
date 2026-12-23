package com.antsfamily.naughtynotes.presentation.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antsfamily.domain.ObserveNotesUseCase
import com.antsfamily.domain.model.NoteModel
import com.antsfamily.domain.model.Other
import com.antsfamily.domain.model.PracticeLocation
import com.antsfamily.domain.model.PracticeType
import com.antsfamily.domain.model.StatInfo
import com.antsfamily.domain.model.toType
import com.antsfamily.naughtynotes.design.navigation.INavigationManager
import com.antsfamily.naughtynotes.presentation.stats.model.StatChipType
import com.antsfamily.naughtynotes.presentation.stats.model.StatsItem
import com.kizitonwose.calendar.core.yearMonth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class StatsViewModel @Inject constructor(
    observeNotesUseCase: ObserveNotesUseCase,
    private val navigationManager: INavigationManager,
) : ViewModel() {

    companion object {
        private const val TOP_NOTES_AMOUNT = 3
        private const val PERCENTAGE_100 = 100.0
    }

    private val intents = MutableSharedFlow<StatsIntent>()

    private val selectedType = MutableStateFlow(StatChipType.ACTIVITY)

    val state: StateFlow<StatsUiState> =
        combine(
            observeNotesUseCase.invoke(),
            selectedType
        ) { notes, type ->
            StatsUiState.Content(
                statItems = getStats(notes, type),
                averageRate = getAverageRate(notes),
                mostActiveMonth = getMostActiveMonth(notes),
                activitiesByMonth = getActivitiesByMonth(notes),
                mostPopularActivity = getMostPopularActivity(notes),
                mostPopularLocation = getMostPopularLocation(notes)
            )
        }.catch {
            StatsUiState.Error(it.toType())
        }.stateIn(
            viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StatsUiState.Loading,
        )

    init {
        viewModelScope.launch {
            intents.collect { intent -> handleIntent(intent) }
        }
    }

    fun sendIntent(intent: StatsIntent) {
        viewModelScope.launch {
            intents.emit(intent)
        }
    }

    private fun getMostActiveMonth(notes: List<NoteModel>): String? {
        val mostActiveMonth = notes
            .groupBy { it.date.yearMonth }
            .mapValues { (_, notes) -> notes.size }
            .maxByOrNull { it.value }

        return mostActiveMonth?.key?.month?.getDisplayName(TextStyle.FULL, Locale.getDefault())
    }

    private fun getAverageRate(notes: List<NoteModel>): BigDecimal {
        val averageRate = notes
            .map { it.experienceRate }
            .average()
            .toString()
            .toBigDecimal()
            .setScale(2, RoundingMode.HALF_UP)

        return averageRate
    }

    private fun getMostPopularActivity(notes: List<NoteModel>): PracticeType? {
        val mostPopularActivity = notes
            .map { it.types }
            .flatten()
            .groupingBy { it }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key

        return mostPopularActivity
    }

    private fun getActivitiesByMonth(notes: List<NoteModel>): Map<String, Int> {
        val activitiesByMonth = notes
            .groupBy { note -> note.date.month }
            .toSortedMap()
            .mapKeys { keys -> keys.key.getDisplayName(TextStyle.SHORT, Locale.getDefault()) }
            .mapValues { value -> value.value.size }

        return activitiesByMonth
    }

    private fun getMostPopularLocation(notes: List<NoteModel>): PracticeLocation? {
        val mostPopularLocation = notes
            .groupingBy { it.location }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key

        return mostPopularLocation
    }


    private fun handleIntent(intent: StatsIntent) = viewModelScope.launch {
        when (intent) {
            is StatsIntent.ShowByType -> selectedType.emit(intent.type)
            StatsIntent.NavigateBack -> navigationManager.navigateBack()
        }
    }

    private suspend fun getStats(
        notes: List<NoteModel>,
        chipType: StatChipType,
    ): List<StatsItem> = withContext(Dispatchers.IO) {
        if (notes.isEmpty()) return@withContext emptyList()

        val countsGrouped: List<Pair<StatInfo, Int>> = when (chipType) {
            StatChipType.ACTIVITY -> {
                notes.flatMap { it.types }
                    .groupingBy { it }
                    .eachCount()
                    .toList()
            }

            StatChipType.PLACE -> {
                notes.groupingBy { it.location }
                    .eachCount()
                    .toList()
            }
        }.sortedByDescending { it.second }

        val totalItemsCount = countsGrouped.sumOf { it.second }
        if (totalItemsCount == 0) return@withContext emptyList()

        if (countsGrouped.size == TOP_NOTES_AMOUNT + 1) {
            return@withContext countsGrouped.map { (info, count) ->
                StatsItem(
                    info = info,
                    value = count,
                    percent = calculatePercent(count, totalItemsCount)
                )
            }
        }

        val topItems = countsGrouped.take(TOP_NOTES_AMOUNT)
        val otherItems = countsGrouped.drop(TOP_NOTES_AMOUNT)
        val otherCount = otherItems.sumOf { it.second }

        val statItems = topItems.map { (info, count) ->
            StatsItem(
                info = info,
                value = count,
                percent = calculatePercent(count, totalItemsCount)
            )
        }

        if (otherItems.isNotEmpty()) {
            statItems + StatsItem(
                info = Other,
                value = otherCount,
                percent = calculatePercent(otherCount, totalItemsCount)
            )
        } else {
            statItems
        }
    }

    private fun calculatePercent(count: Int, total: Int): BigDecimal {
        return BigDecimal.valueOf(PERCENTAGE_100 * count / total)
            .setScale(1, RoundingMode.HALF_UP)
    }
}
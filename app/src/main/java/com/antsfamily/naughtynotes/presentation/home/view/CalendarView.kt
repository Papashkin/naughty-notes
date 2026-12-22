package com.antsfamily.naughtynotes.presentation.home.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antsfamily.naughtynotes.R
import com.antsfamily.naughtynotes.presentation.util.CALENDAR_VIEW_MONTH_AMOUNT
import com.antsfamily.naughtynotes.presentation.util.debouncedClickable
import com.antsfamily.naughtynotes.ui.theme.Padding
import com.kizitonwose.calendar.compose.CalendarLayoutInfo
import com.kizitonwose.calendar.compose.HorizontalCalendar
import com.kizitonwose.calendar.compose.rememberCalendarState
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.CalendarMonth
import com.kizitonwose.calendar.core.DayPosition
import com.kizitonwose.calendar.core.OutDateStyle
import com.kizitonwose.calendar.core.daysOfWeek
import com.kizitonwose.calendar.core.nextMonth
import com.kizitonwose.calendar.core.previousMonth
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle

@Composable
fun CalendarView(
    modifier: Modifier = Modifier,
    yearMonth: YearMonth,
    datesWithNotes: Set<LocalDate>,
    onMonthChanged: (YearMonth) -> Unit,
    onDayClick: (LocalDate) -> Unit,
) {
    Column(
        modifier = modifier
            .heightIn(max = 440.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainer)
    ) {
        CalendarContent(
            yearMonth = yearMonth,
            datesWithNotes = datesWithNotes,
            onMonthChanged = { onMonthChanged(it) },
            onDayClick = { onDayClick(it) }
        )
    }
}

@Composable
fun CalendarContent(
    yearMonth: YearMonth,
    datesWithNotes: Set<LocalDate>,
    onMonthChanged: (YearMonth) -> Unit,
    onDayClick: (LocalDate) -> Unit,
) {
    val currentDay = remember { LocalDate.now() }
    val daysOfWeek = remember { daysOfWeek() }
    val titleMonth = remember { mutableStateOf(yearMonth) }

    val locale = LocalLocale.current.platformLocale
    val daysOfWeekNames = remember(daysOfWeek, locale) {
        daysOfWeek.map { it.getDisplayName(TextStyle.SHORT, locale) }
    }
    val currentMonth = remember(titleMonth.value, locale) {
        titleMonth.value.month.getDisplayName(TextStyle.FULL, locale).plus(" ").plus(titleMonth.value.year)
    }

    val state = rememberCalendarState(
        startMonth = yearMonth.minusMonths(CALENDAR_VIEW_MONTH_AMOUNT),
        endMonth = yearMonth.plusMonths(CALENDAR_VIEW_MONTH_AMOUNT),
        firstVisibleMonth = yearMonth,
        firstDayOfWeek = daysOfWeek.first(),
        outDateStyle = OutDateStyle.EndOfGrid
    )

    LaunchedEffect(yearMonth) {
        if (state.firstVisibleMonth.yearMonth != yearMonth) {
            state.animateScrollToMonth(yearMonth)
        }
    }

    LaunchedEffect(state) {
        snapshotFlow { state.layoutInfo.firstMostVisibleMonth()?.yearMonth }
            .filterNotNull()
            .distinctUntilChanged()
            .collect { month ->
                titleMonth.value = month
            }
    }

    // 2. Notify ViewModel ONLY after scroll finishes to prevent mid-swipe recomposition lag
    LaunchedEffect(state) {
        snapshotFlow { state.isScrollInProgress }
            .filter { !it }
            .map { state.layoutInfo.firstMostVisibleMonth()?.yearMonth }
            .filterNotNull()
            .distinctUntilChanged()
            .collect { yearMonth ->
                onMonthChanged(yearMonth)
            }
    }

    val coroutineScope = rememberCoroutineScope()

    CalendarTitle(
        modifier = Modifier.padding(vertical = Padding.regular, horizontal = Padding.small),
        currentMonth = currentMonth,
        goToPrevious = {
            coroutineScope.launch {
                state.animateScrollToMonth(state.firstVisibleMonth.yearMonth.previousMonth)
            }
        },
        goToNext = {
            coroutineScope.launch {
                state.animateScrollToMonth(state.firstVisibleMonth.yearMonth.nextMonth)
            }
        },
    )
    HorizontalCalendar(
        modifier = Modifier.background(MaterialTheme.colorScheme.surfaceContainer),
        state = state,
        dayContent = { day ->
            Day(
                day = day,
                currentDay = currentDay,
                isWithRecords = day.date in datesWithNotes,
                onClick = { onDayClick(it) }
            )
        },
        monthHeader = {
            MonthHeader(daysOfWeek = daysOfWeekNames)
        },
    )
}

@Composable
private fun MonthHeader(daysOfWeek: List<String>) {
    Row(modifier = Modifier.fillMaxWidth()) {
        for (dayOfWeek in daysOfWeek) {
            Text(
                text = dayOfWeek,
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 8.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun Day(
    day: CalendarDay,
    currentDay: LocalDate,
    isWithRecords: Boolean,
    onClick: (LocalDate) -> Unit
) {
    val isDayInCurrentMonth = day.position == DayPosition.MonthDate

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .padding(Padding.x_small)
            .clip(MaterialTheme.shapes.small)
            .background(
                color = if (isDayInCurrentMonth && day.date == currentDay) {
                    MaterialTheme.colorScheme.primary
                } else {
                    Color.Transparent
                }
            )
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = { onClick(day.date) },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = day.date.dayOfMonth.toString(),
            style = MaterialTheme.typography.bodySmall,
            color = when (day.position) {
                DayPosition.MonthDate -> when {
                    (day.date == currentDay) -> MaterialTheme.colorScheme.onPrimary
                    else -> MaterialTheme.colorScheme.onSurface
                }

                else -> MaterialTheme.colorScheme.surface
            },
        )

        if (isWithRecords && isDayInCurrentMonth) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_heart_filled),
                tint = if (day.date == currentDay) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.primary
                },
                contentDescription = "Date contains at least one record",
                modifier = Modifier
                    .padding(Padding.tiny)
                    .size(12.dp)
                    .align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
fun CalendarTitle(
    modifier: Modifier,
    currentMonth: String,
    goToPrevious: () -> Unit,
    goToNext: () -> Unit,
) {
    Row(
        modifier = modifier.height(40.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CalendarNavigationIcon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = "Previous",
            onClick = goToPrevious,
        )
        Text(
            modifier = Modifier
                .weight(1f)
                .testTag("MonthTitle"),
            text = currentMonth,
            fontSize = 22.sp,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium,
        )
        CalendarNavigationIcon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = "Next",
            onClick = goToNext,
        )
    }
}

@Composable
private fun CalendarNavigationIcon(
    imageVector: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) = Box(
    modifier = Modifier
        .fillMaxHeight()
        .aspectRatio(1f)
        .clip(shape = CircleShape)
        .debouncedClickable(role = Role.Button, onClick = onClick),
) {
    Icon(
        modifier = Modifier
            .fillMaxSize()
            .padding(Padding.x_small)
            .align(Alignment.Center),
        imageVector = imageVector,
        tint = MaterialTheme.colorScheme.primary,
        contentDescription = contentDescription,
    )
}

private fun CalendarLayoutInfo.firstMostVisibleMonth(viewportPercent: Float = 50f): CalendarMonth? {
    return if (visibleMonthsInfo.isEmpty()) {
        null
    } else {
        val viewportSize = (viewportEndOffset + viewportStartOffset) * viewportPercent / 100f
        visibleMonthsInfo.firstOrNull { itemInfo ->
            if (itemInfo.offset < 0) {
                itemInfo.offset + itemInfo.size >= viewportSize
            } else {
                itemInfo.size - itemInfo.offset >= viewportSize
            }
        }?.month
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun CalendarViewPreview() {
    val dateWithNotes = setOf(
        LocalDate.of(2025, Month.JULY, 19),
        LocalDate.of(2025, Month.JULY, 21),
        LocalDate.of(2025, Month.JULY, 25),
        LocalDate.of(2025, Month.JULY, 30),
    )

    CalendarView(
        yearMonth = YearMonth.of(2025, Month.MARCH),
        datesWithNotes = dateWithNotes,
        onMonthChanged = {},
        onDayClick = {})
}
package com.tamaqai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tamaqai.R
import com.tamaqai.data.local.PhotoStore
import com.tamaqai.domain.model.*
import com.tamaqai.domain.usecase.DiaryTotals
import com.tamaqai.ui.components.*
import com.tamaqai.ui.theme.*
import java.time.*
import java.time.format.DateTimeFormatter
import androidx.compose.ui.platform.testTag

@Composable fun HistoryScreen(vm: DailyViewModel, photos: PhotoStore, onEdit: (String)->Unit,
    onDay: (LocalDate)->Unit, bottomSpace: Dp = 20.dp) {
    val state by vm.state.collectAsStateWithLifecycle()
    var monthText by rememberSaveable { mutableStateOf(YearMonth.now().toString()) }
    var dayText by rememberSaveable { mutableStateOf<String?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var repeat by remember { mutableStateOf<Meal?>(null) }
    val month = YearMonth.parse(monthText)
    val day = dayText?.let(LocalDate::parse)
    val today = LocalDate.now()
    fun date(meal: Meal) = Instant.ofEpochMilli(meal.timestamp).atZone(meal.zoneId?.let(ZoneId::of) ?: ZoneId.systemDefault()).toLocalDate()
    val confirmed = state.meals.filter { it.status == MealStatus.Confirmed }
    val counts = confirmed.groupingBy(::date).eachCount()
    val filtered = confirmed.filter {
        val d = date(it)
        (query.isNotBlank() || YearMonth.from(d) == month && (day == null || d == day)) &&
            it.nutrition.name.contains(query.trim(), ignoreCase=true)
    }
    val incompleteCount = state.incompleteCatalogMeals.count {
        val recordDate = DiaryTotals.dateOf(it)
        (query.isNotBlank() || YearMonth.from(recordDate) == month && (day == null || recordDate == day)) &&
            it.nutrition.name.contains(query.trim(), ignoreCase = true)
    }
    // Keep calendar cells >=48dp at 360dp; align its heading/search with other screens.
    LazyColumn(Modifier.fillMaxSize().imePadding(), contentPadding=PaddingValues(12.dp,20.dp,12.dp,bottomSpace),
        verticalArrangement=Arrangement.spacedBy(16.dp)) {
        item { Text(stringResource(R.string.history),Modifier.padding(horizontal=8.dp), style=MaterialTheme.typography.headlineLarge) }
        item(key = "search") {
            WellnessTextField(query, { query = it }, label = { Text(stringResource(R.string.history_search)) },
                singleLine = true, leadingIcon = { Icon(Icons.Outlined.Search, null) },
                trailingIcon = if (query.isNotEmpty()) ({
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Outlined.Close, stringResource(R.string.history_clear_search))
                    }
                }) else null, modifier = Modifier.fillMaxWidth().testTag("history-query"), colors = wellnessFieldColors())
        }
        if (query.isBlank()) item(key = "calendar") {
            HistoryCalendar(month, today, day, counts,
                onMonth = { monthText = it.toString(); dayText = null },
                onSelect = { dayText = it?.toString() },
                onOpen = onDay)
        }
        if (incompleteCount > 0) item { IncompleteNutritionNotice(incompleteCount) }
        if(state.loading) item { WellnessLoadingIndicator() }
        state.error?.let { error -> item {
            Text(stringResource(error), color = MaterialTheme.colorScheme.error)
            WellnessTextButton(vm::retry) { Text(stringResource(R.string.retry)) }
        } }
        if(!state.loading && state.error == null && filtered.isEmpty()) item { EmptyState(stringResource(R.string.history_empty_title),stringResource(R.string.history_empty_body),scene=CeramicScene.History) }
        itemsIndexed(filtered, key = { _, meal -> meal.uid }) { index, meal ->
            Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
                if (index == 0 || date(filtered[index - 1]) != date(meal)) {
                    Text(dateLabel(date(meal)), Modifier.semantics { heading() }, color=TextSecondary,
                        style=MaterialTheme.typography.labelMedium)
                }
                MealCard(meal,photos,{onEdit(meal.uid)},onRepeat={repeat=meal})
            }
        }
    }
    repeat?.let { meal -> CalendarDialog(day ?: LocalDate.now(),{repeat=null}) { target -> vm.repeat(meal.uid,target,onEdit);repeat=null } }
}

@Composable
internal fun HistoryCalendar(
    month: YearMonth, today: LocalDate, selected: LocalDate?, counts: Map<LocalDate, Int>,
    onMonth: (YearMonth) -> Unit, onSelect: (LocalDate?) -> Unit, onOpen: (LocalDate) -> Unit,
) {
    val locale = com.tamaqai.ui.appLocale()
    WellnessCard(Modifier.fillMaxWidth().testTag("history-calendar"), contentPadding = 0.dp, contentSpacing = 0.dp) {
        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton({ onMonth(month.minusMonths(1)) }) {
                Icon(Icons.Outlined.ChevronLeft, stringResource(R.string.previous_month))
            }
            Text(month.format(DateTimeFormatter.ofPattern("LLLL yyyy", locale)), Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium)
            IconButton({ onMonth(month.plusMonths(1)) }) {
                Icon(Icons.Outlined.ChevronRight, stringResource(R.string.next_month))
            }
        }
        Row(Modifier.fillMaxWidth()) {
            DayOfWeek.entries.forEach { day ->
                Text(day.getDisplayName(java.time.format.TextStyle.SHORT_STANDALONE, locale), Modifier.weight(1f),
                    color = TextSecondary, textAlign = TextAlign.Center)
            }
        }
        val leadingDays = month.atDay(1).dayOfWeek.value - 1
        repeat((leadingDays + month.lengthOfMonth() + 6) / 7) { week ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                repeat(7) { weekday ->
                    val number = week * 7 + weekday - leadingDays + 1
                    if (number in 1..month.lengthOfMonth()) {
                        val date = month.atDay(number)
                        HistoryDay(date, counts[date] ?: 0, today == date, selected == date,
                            onClick = { onSelect(date) }, modifier = Modifier.weight(1f))
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        Text(stringResource(R.string.history_calendar_hint), Modifier.padding(16.dp),
            style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        if (selected != null) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WellnessTextButton({ onSelect(null) }, Modifier.weight(1f)) { Text(stringResource(R.string.whole_month)) }
                WellnessTextButton({ onOpen(selected) }, Modifier.weight(1f)) { Text(stringResource(R.string.open_day)) }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun HistoryDay(date: LocalDate, count: Int, today: Boolean, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val description = stringResource(R.string.history_day_accessibility, dateLabel(date), count)
    val interactions = remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    val shape = RoundedCornerShape(10.dp)
    Box(modifier.heightIn(min = 52.dp).testTag("history-day-$date")
        .selectable(selected, interactionSource = interactions, indication = null, role = Role.Button, onClick = onClick)
        .semantics { contentDescription = description }, contentAlignment = Alignment.Center) {
        // The full seventh of the week is tappable; only the inset marker paints a fill, outline or ripple.
        Column(Modifier.padding(horizontal = 4.dp, vertical = 3.dp).widthIn(max = 48.dp).fillMaxWidth()
            .heightIn(min = 42.dp).testTag("history-day-marker-$date").clip(shape)
            .background(if (selected) SelectedSurface else Color.Transparent)
            .then(if (today || focused) Modifier.border(1.dp, if (focused) AccentBrown else ControlOutline, shape) else Modifier)
            .indication(interactions, ripple()).padding(horizontal = 1.dp, vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(date.dayOfMonth.toString(), color = if (selected) AccentBrown else TextPrimary,
                style = MaterialTheme.typography.bodyMedium)
            if (count > 0) Text(count.toString(), color = AccentBrown, style = MaterialTheme.typography.labelSmall)
        }
    }
}

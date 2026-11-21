package com.tamaqai.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tamaqai.R
import com.tamaqai.data.local.PhotoStore
import com.tamaqai.domain.model.Meal
import com.tamaqai.ui.components.*
import com.tamaqai.ui.theme.TextSecondary
import com.tamaqai.ui.theme.WellnessMotion
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import java.time.LocalTime
import java.time.LocalDate

@Composable
fun HomeScreen(homeViewModel: HomeViewModel, dailyViewModel: DailyViewModel, photos: PhotoStore,
    onEdit: (String) -> Unit, onProfile: () -> Unit, modifier: Modifier = Modifier, history: Boolean = false, onMenu:()->Unit={},onAdd: () -> Unit = {}, bottomSpace: androidx.compose.ui.unit.Dp = 20.dp,onPlan:()->Unit={},onDailyPlan:()->Unit={},
    onScan: () -> Unit = onAdd, onManual: () -> Unit = onAdd, menuFocusRequester: FocusRequester? = null) {
    val state by homeViewModel.uiState.collectAsStateWithLifecycle()
    var delete by remember { mutableStateOf<Meal?>(null) }
    var repeat by remember { mutableStateOf<Meal?>(null) }
    val container=(LocalContext.current.applicationContext as com.tamaqai.TamaqApplication).container
    val settings=container.settings
    val profile by container.account.profileState.collectAsStateWithLifecycle()
    val planningPreview = remember(container) {
        container.planningRepository.workspace.catch { failure ->
            if (failure is CancellationException) throw failure
            // A stale owner must not leave a previous account's preview or crash the diary.
            emit(null)
        }
    }
    val planning by planningPreview.collectAsStateWithLifecycle(initialValue=null)
    val hour by produceState(LocalTime.now().hour) {
        while(true) { value=LocalTime.now().hour; delay(60_000) }
    }
    val historyGoals by settings.history.collectAsStateWithLifecycle()
    val goals=historyGoals.lastOrNull {it.date<=state.date}?.targets ?: com.tamaqai.domain.model.DailyGoals()
    var nutrient by remember {mutableStateOf<Int?>(null)}
    val greeting: @Composable () -> Unit = {
        HomeGreeting(profile.name.takeIf { container.owner != "guest" }, hour, onMenu, history, menuFocusRequester)
    }
    val datePicker: @Composable () -> Unit = { DateSelector(state.date, homeViewModel::selectDate) }
    val calories: @Composable () -> Unit = {
        CaloriesCard(state.calories, goals.calories, onProfile,
            label = if (state.incompleteNutritionCount > 0) stringResource(R.string.catalog_totals_known_only) else null,
            onDetails = { nutrient = 0 })
    }
    val macros: @Composable () -> Unit = { MacroCards(state.protein, state.fat, state.carbs, goals) { nutrient = it } }
    val actions: @Composable () -> Unit = {
        HomeFoodActions(onScan, onManual, onAdd,
            if (container.standalone != null) R.string.standalone_example else R.string.home_scan_food,
            showAnalysisDisclosure = container.standalone == null)
    }
    val plan: @Composable () -> Unit = {
        PlanningHomePreview(planning, state.date.toString(), onPlan, container.plans.hasPendingGeneration, onDailyPlan)
    }
    BoxWithConstraints(modifier.fillMaxSize()) {
        // Read the space left after navigation and window insets, including split-screen windows.
        val dateWidth = if (maxWidth >= 760.dp) 320.dp else 256.dp
        val wide = maxWidth >= 600.dp
        val chartHeight = if (maxHeight < 580.dp) 108.dp else 144.dp
        LazyVerticalGrid(
            columns = GridCells.Fixed(if (wide) 2 else 1),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = bottomSpace),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp),
        ) {
            item(key = "greeting", span = { GridItemSpan(maxLineSpan) }) {
                if (wide) Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { greeting() }
                    Box(Modifier.width(dateWidth)) { datePicker() }
                } else greeting()
            }
            if (!wide) item(key = "date") { datePicker() }
            if (state.loading) item(span = { GridItemSpan(maxLineSpan) }) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    WellnessLoadingIndicator()
                    Text(stringResource(R.string.data_loading))
                }
            }
            state.error?.let { error -> item(span = { GridItemSpan(maxLineSpan) }) {
                Column {
                    Text(messageText(error), color = MaterialTheme.colorScheme.error)
                    WellnessTextButton(onClick = homeViewModel::retry) { Text(stringResource(R.string.retry)) }
                }
            } }
            if (state.incompleteNutritionCount > 0) item(key = "incomplete-total", span = { GridItemSpan(maxLineSpan) }) {
                IncompleteNutritionNotice(state.incompleteNutritionCount)
            }
            if (wide) {
                item(key = "metrics") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { calories(); macros() }
                }
                item(key = "plan-and-actions") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { plan(); actions() }
                }
                item(key = "weight-trend", span = { GridItemSpan(maxLineSpan) }) {
                    DashboardWeightTrend(dailyViewModel, state.date, chartHeight)
                }
            } else {
                item(key = "calories") { calories() }
                item(key = "macros") { macros() }
                item(key = "food-actions") { actions() }
                item(key = "plan-preview") { plan() }
            }
            item(key = "meals-title", span = { GridItemSpan(maxLineSpan) }) {
                Row(Modifier.fillMaxWidth().padding(top = 5.dp), horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.meals_heading), Modifier.weight(1f).semantics { heading() },
                        style = MaterialTheme.typography.titleLarge)
                    Text(pluralStringResource(R.plurals.meal_count, state.meals.size, state.meals.size), color = TextSecondary,
                        style = MaterialTheme.typography.labelMedium)
                }
            }
            if (!state.loading && state.meals.isEmpty()) item(span = { GridItemSpan(maxLineSpan) }) { HomeEmptyDiary(onAdd) }
            items(state.meals, key = Meal::uid) { meal ->
                Box(Modifier.animateItem(
                    fadeInSpec = tween(WellnessMotion.enter),
                    placementSpec = tween(WellnessMotion.enter),
                    fadeOutSpec = tween(WellnessMotion.exit))) {
                    MealCard(meal, photos, { homeViewModel.open(meal.uid, onEdit) },
                        { dailyViewModel.favorite(meal.uid) }, { repeat = meal }, { delete = meal })
                }
            }
            if (state.drafts.isNotEmpty()) {
                item(key = "drafts-title", span = { GridItemSpan(maxLineSpan) }) {
                    Column {
                        Text(stringResource(R.string.drafts_heading), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
                        Text(stringResource(R.string.drafts_hint), color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                    }
                }
                items(state.drafts, key = Meal::uid) { meal ->
                    MealCard(meal, photos, { homeViewModel.open(meal.uid, onEdit) }, onDelete = { delete = meal })
                }
            }
        }
    }
    delete?.let { meal ->
        ConfirmDialog(R.string.meal_delete_title, R.string.meal_delete_body, { delete = null },
            { dailyViewModel.deleteMeal(meal.uid); delete = null })
    }
    repeat?.let { meal -> CalendarDialog(state.date, { repeat = null }) { target ->
        homeViewModel.selectDate(target)
        dailyViewModel.repeat(meal.uid, target, onEdit)
        repeat = null
    } }
    nutrient?.let {index->NutrientSheet(index,state.date,listOf(state.calories,state.protein,state.fat,state.carbs)[index],listOf(goals.calories,goals.protein,goals.fat,goals.carbs)[index],{nutrient=null},{nutrient=null;onProfile()},state.incompleteNutritionCount)}
}

@Composable private fun DashboardWeightTrend(daily: DailyViewModel, end: LocalDate, chartHeight: Dp) {
    val diary by daily.state.collectAsStateWithLifecycle()
    val start = end.minusDays(29)
    val measurements = remember(diary.weights, start, end) {
        diary.weights.filter { it.date in start..end }.sortedBy { it.date }
    }
    WellnessCard(Modifier.fillMaxWidth(), contentPadding = 14.dp, contentSpacing = 6.dp) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.weight_chart), Modifier.weight(1f).semantics { heading() },
                style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.days_30), style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            measurements.lastOrNull()?.let { latest ->
                Text(stringResource(R.string.weight_value, decimal(latest.kilograms)),
                    style = MaterialTheme.typography.titleMedium)
            }
        }
        if (measurements.isEmpty()) {
            Text(stringResource(if (diary.loading) R.string.data_loading else R.string.chart_period_empty),
                style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        } else {
            DataChart(measurements.map { it.date.toEpochDay() to it.kilograms }, start, end, bars = false, axisHeight = chartHeight)
            Text(stringResource(if (measurements.size == 1) R.string.single_weight_hint else R.string.weight_chart_hint),
                style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}

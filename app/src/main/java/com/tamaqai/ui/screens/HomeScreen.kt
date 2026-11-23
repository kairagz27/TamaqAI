package com.tamaqai.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.testTag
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

// These slots precede the diary in the adaptive grid. Use the same order to render and to reveal a saved meal.
private enum class HomeBlock(val key: String, val halfWidth: Boolean = false) {
    Greeting("greeting"), Date("date"), Loading("loading"), Error("error"), Incomplete("incomplete-total"),
    Metrics("metrics", true), PlanActions("plan-and-actions", true), Weight("weight-trend"),
    Calories("calories"), Macros("macros"), Actions("food-actions"), Plan("plan-preview"), Meals("meals-title")
}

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
        val grid = rememberLazyGridState()
        val blocks = buildList {
            add(HomeBlock.Greeting)
            if (!wide) add(HomeBlock.Date)
            if (state.loading) add(HomeBlock.Loading)
            if (state.error != null) add(HomeBlock.Error)
            if (state.incompleteNutritionCount > 0) add(HomeBlock.Incomplete)
            if (wide) addAll(listOf(HomeBlock.Metrics, HomeBlock.PlanActions, HomeBlock.Weight))
            else addAll(listOf(HomeBlock.Calories, HomeBlock.Macros, HomeBlock.Actions, HomeBlock.Plan))
            add(HomeBlock.Meals)
        }
        var expandedMask by rememberSaveable(container.owner, state.date.toString()) { mutableIntStateOf(0) }
        val rows = remember(state.meals, expandedMask) { diaryRows(state.meals, expandedMask) }
        val reveal by homeViewModel.savedMealToReveal.collectAsStateWithLifecycle()
        LaunchedEffect(reveal, state.date, state.meals, rows, blocks.size, wide) {
            val target = reveal ?: return@LaunchedEffect
            if (target.date != state.date || state.meals.none { it.uid == target.uid && it.mealType == target.type }) return@LaunchedEffect
            val entryIndex = rows.indexOfFirst { it is DiaryRow.Entry && it.meal.uid == target.uid }
            if (entryIndex < 0) {
                expandedMask = expandedMask or target.type.sectionBit
                return@LaunchedEffect
            }
            val headerIndex = rows.indexOfLast { it is DiaryRow.Header && it.type == target.type }
            val firstLine = if (wide) 2 else 1
            val anchor = if (entryIndex - headerIndex in 1..firstLine) headerIndex else entryIndex
            grid.scrollToItem(blocks.size + anchor)
            homeViewModel.finishReveal(target)
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(if (wide) 2 else 1),
            state = grid,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = bottomSpace),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp),
        ) {
            items(blocks, key = HomeBlock::key, span = { GridItemSpan(if (it.halfWidth) 1 else maxLineSpan) }) { block ->
                when (block) {
                    HomeBlock.Greeting -> if (wide) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.weight(1f)) { greeting() }
                            Box(Modifier.width(dateWidth)) { datePicker() }
                        }
                    } else greeting()
                    HomeBlock.Date -> datePicker()
                    HomeBlock.Loading -> Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        WellnessLoadingIndicator()
                        Text(stringResource(R.string.data_loading))
                    }
                    HomeBlock.Error -> state.error?.let { error ->
                        Column {
                            Text(messageText(error), color = MaterialTheme.colorScheme.error)
                            WellnessTextButton(onClick = homeViewModel::retry) { Text(stringResource(R.string.retry)) }
                        }
                    }
                    HomeBlock.Incomplete -> IncompleteNutritionNotice(state.incompleteNutritionCount)
                    HomeBlock.Metrics -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { calories(); macros() }
                    HomeBlock.PlanActions -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { plan(); actions() }
                    HomeBlock.Weight -> DashboardWeightTrend(dailyViewModel, state.date, chartHeight)
                    HomeBlock.Calories -> calories()
                    HomeBlock.Macros -> macros()
                    HomeBlock.Actions -> actions()
                    HomeBlock.Plan -> plan()
                    HomeBlock.Meals -> Row(Modifier.fillMaxWidth().testTag("diary-sections").padding(top = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.meals_heading), Modifier.weight(1f).semantics { heading() },
                            style = MaterialTheme.typography.titleLarge)
                        Text(pluralStringResource(R.plurals.meal_count, state.meals.size, state.meals.size), color = TextSecondary,
                            style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            items(rows, key = DiaryRow::key, span = { GridItemSpan(if (it is DiaryRow.Entry) 1 else maxLineSpan) }) { row ->
                when (row) {
                    is DiaryRow.Header -> MealSectionHeader(row) { expandedMask = expandedMask xor row.type.sectionBit }
                    is DiaryRow.Empty -> Text(stringResource(R.string.meal_section_empty),
                        Modifier.padding(start = 16.dp, end = 16.dp, bottom = 4.dp),
                        style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    is DiaryRow.Entry -> {
                        val meal = row.meal
                        Box(Modifier.testTag("grouped-meal-${meal.uid}").animateItem(
                            fadeInSpec = tween(WellnessMotion.enter),
                            placementSpec = tween(WellnessMotion.enter),
                            fadeOutSpec = tween(WellnessMotion.exit))) {
                            MealCard(meal, photos, { homeViewModel.open(meal.uid, onEdit) },
                                { dailyViewModel.favorite(meal.uid) }, { repeat = meal }, { delete = meal })
                        }
                    }
                }
            }
            if (!state.loading && state.meals.isEmpty()) item(key = "empty-diary", span = { GridItemSpan(maxLineSpan) }) { HomeEmptyDiary(onAdd) }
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

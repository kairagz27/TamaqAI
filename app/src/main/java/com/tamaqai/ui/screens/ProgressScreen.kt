package com.tamaqai.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.SemanticsPropertyKey
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext
import kotlinx.coroutines.withContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tamaqai.R
import com.tamaqai.domain.model.WeightEntry
import com.tamaqai.domain.usecase.ProgressSummary
import com.tamaqai.domain.usecase.DiaryTotals
import com.tamaqai.ui.components.*
import com.tamaqai.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

fun decimal(value: Double, precision: Int = 1) = java.text.NumberFormat.getNumberInstance(com.tamaqai.ui.appLocale()).apply { maximumFractionDigits = precision }.format(value)

@Composable fun ProgressScreen(vm: DailyViewModel, bottomSpace: androidx.compose.ui.unit.Dp = 20.dp) {
    val state by vm.state.collectAsStateWithLifecycle()
    var period by rememberSaveable { mutableIntStateOf(30) }
    var edit by remember { mutableStateOf<WeightEntry?>(null) }
    var add by remember { mutableStateOf(false) }
    var delete by remember { mutableStateOf<WeightEntry?>(null) }
    val end = LocalDate.now()
    val firstMealDay = state.meals.filter { DiaryTotals.isCounted(it) || it.details.catalogPendingManual }
        .minOfOrNull { DiaryTotals.dateOf(it) }
    val start = if (period == 0) listOfNotNull(firstMealDay, state.weights.firstOrNull()?.date, end).minOrNull()!!
        else end.minusDays(period - 1L)
    val weights = state.weights.filter { !it.date.isBefore(start) && !it.date.isAfter(end) }
    val days = ProgressSummary.observedDays(state.meals, start, end)
    val incompleteCount = state.incompleteCatalogMeals.count {
        val date = DiaryTotals.dateOf(it)
        !date.isBefore(start) && !date.isAfter(end)
    }
    val latest = state.weights.lastOrNull { !it.date.isAfter(end) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start=16.dp, top=16.dp, end=16.dp, bottom=bottomSpace),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text(stringResource(R.string.progress), Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge) }
        item { PeriodPicker(period) { period = it } }
        if (state.loading) item { WellnessLoadingIndicator() }
        item {
            WellnessCard(Modifier.fillMaxWidth(), contentPadding = 16.dp, contentSpacing = 9.dp) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(stringResource(R.string.weight_title), style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                        latest?.let {
                            Text(stringResource(R.string.weight_value, decimal(it.kilograms)),
                                style = MaterialTheme.typography.displaySmall.copy(fontFamily = BodyFont), color = TextPrimary)
                            Text(dateLabel(it.date), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                    FilledTonalIconButton(onClick = { add = true }, enabled = !state.loading && !state.busy,
                        modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Outlined.Add, stringResource(R.string.add_weight))
                    }
                }
            }
        }
        if (weights.isEmpty() && !state.loading) item {
            if (latest == null) EmptyState(stringResource(R.string.weight_empty_title),
                stringResource(R.string.weight_empty_body), scene = CeramicScene.History)
            else WellnessCard(Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.weight_chart), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.chart_period_empty), color = TextSecondary)
            }
        }
        if (weights.isNotEmpty()) item {
            WellnessCard(Modifier.fillMaxWidth(), contentPadding = 16.dp, contentSpacing = 8.dp) {
                Text(stringResource(R.string.weight_chart), style = MaterialTheme.typography.titleLarge)
                DataChart(weights.map { it.date.toEpochDay() to it.kilograms }, start, end, false)
                if (weights.size == 1) Text(stringResource(R.string.single_weight_hint), color=TextSecondary, style=MaterialTheme.typography.bodySmall)
                Text(stringResource(R.string.weight_chart_hint), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
        item {
            TamaqCard(Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.calories_chart), style = MaterialTheme.typography.titleLarge)
                IncompleteNutritionNotice(incompleteCount)
                if (days.isEmpty()) Text(stringResource(R.string.calories_empty), color = TextSecondary)
                else {
                    DataChart(days.map { it.date.toEpochDay() to it.calories.toDouble() }, start, end, true)
                    Text(stringResource(R.string.calories_average), color = TextSecondary)
                    Text(stringResource(R.string.calories_value, days.map { it.calories }.average().roundToInt()), style = MaterialTheme.typography.headlineMedium.copy(fontFamily=BodyFont))
                    Text(stringResource(R.string.protein_average), color = TextSecondary)
                    Text(stringResource(R.string.protein_average_value, decimal(days.map { it.protein }.average())), style = MaterialTheme.typography.headlineSmall.copy(fontFamily=BodyFont))
                    Text(stringResource(R.string.average_basis, days.size), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }
        items(weights.asReversed(), key = WeightEntry::id) { entry ->
            TamaqCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.weight_value, decimal(entry.kilograms)), style = MaterialTheme.typography.titleLarge.copy(fontFamily=BodyFont))
                        Text(dateLabel(entry.date), color = TextSecondary)
                    }
                    IconButton(onClick = { edit = entry }, enabled = !state.busy) { Icon(Icons.Outlined.Edit, stringResource(R.string.edit_weight)) }
                    IconButton(onClick = { delete = entry }, enabled = !state.busy) { Icon(Icons.Outlined.DeleteOutline, stringResource(R.string.delete)) }
                }
            }
        }
        if (days.isNotEmpty()) {
            item { Text(stringResource(R.string.observed_days), style = MaterialTheme.typography.titleLarge) }
            items(days, key = { it.date }) { day ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${dateLabel(day.date)} · ${stringResource(R.string.calories_value, day.calories)} · ${stringResource(R.string.protein)} ${stringResource(R.string.grams, day.protein)}",
                        style = MaterialTheme.typography.bodySmall)
                    if (day.incompleteNutritionCount > 0) Text(stringResource(R.string.catalog_totals_partial_day),
                        style = MaterialTheme.typography.labelSmall, color = WarningColor)
                }
            }
        }
    }
    if (add || edit != null) WeightDialog(edit, { add = false; edit = null }) { vm.saveWeight(it); add = false; edit = null }
    delete?.let { entry -> ConfirmDialog(R.string.weight_delete_title, R.string.weight_delete_body,
        { delete = null }, { vm.deleteWeight(entry.id); delete = null }) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable private fun PeriodPicker(period: Int, select: (Int) -> Unit) {
    FlowRow(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)) {
        listOf(7 to R.string.days_7, 30 to R.string.days_30, 90 to R.string.days_90, 0 to R.string.period_all).forEach { (days, label) ->
            val active = period == days
            Box(Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp).clip(CircleShape)
                .selectable(selected = active, role = Role.RadioButton, onClick = { select(days) }),
                contentAlignment = Alignment.Center) {
                Text(stringResource(label), Modifier.background(if (active) SelectedSurface else CardSurface, CircleShape)
                    .border(.75.dp, if (active) AccentBrown else ControlOutline, CircleShape)
                    .padding(horizontal = 11.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium, color = if (active) AccentBrown else TextSecondary)
            }
        }
    }
}

// Custom test semantics are not announced by accessibility services.
internal val ChartReveal = SemanticsPropertyKey<Float>("ChartReveal")

@Composable internal fun DataChart(points: List<Pair<Long, Double>>, start: LocalDate, end: LocalDate, bars: Boolean,
    animationContext: CoroutineContext = EmptyCoroutineContext, axisHeight: androidx.compose.ui.unit.Dp = 152.dp) {
    val observations = remember(points, start, end) { WeightCurve.points(points, start.toEpochDay(), end.toEpochDay()) }
    if (observations.isEmpty()) return
    val curve = remember(observations, bars) { if (bars) emptyList() else WeightCurve.segments(observations) }
    val reveal = remember(observations, start, end, bars) { Animatable(if (bars) 1f else 0f) }
    LaunchedEffect(reveal) {
        // Standard Compose animation observes the system animator-duration scale, including zero.
        if (!bars) withContext(animationContext) { reveal.animateTo(1f, tween(900, easing = FastOutSlowInEasing)) }
    }
    val min = if (bars) 0.0 else observations.minOf { it.value } - 1
    val peak = observations.maxOf { it.value }
    // An even upper bound keeps all three calorie ticks distinct and integral, including a 0–1 kcal day.
    val max = if (bars) 2.0 * kotlin.math.ceil(peak / 2.0).coerceAtLeast(1.0) else peak.coerceAtLeast(min + 1)
    val levels = listOf(max, (min + max) / 2, min)
    val description = stringResource(R.string.chart_range, decimal(min), decimal(max))
    val axisInset = with(androidx.compose.ui.platform.LocalDensity.current) { MaterialTheme.typography.labelSmall.lineHeight.toDp() / 2 }
    val grid = BorderSoft
    val plot = AccentBrown
    val halo = SelectedSurface
    val card = CardSurface
    val firstDay = start.toEpochDay()
    val daySpan = end.toEpochDay() - firstDay
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Column(Modifier.width(IntrinsicSize.Max).height(axisHeight), verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.End) {
            levels.forEach { value ->
                Text(decimal(value, if (bars) 0 else 1),
                    style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Spacer(Modifier.fillMaxWidth().height(axisHeight).testTag(if (bars) "calories-chart" else "weight-chart")
                .semantics { contentDescription = description; this[ChartReveal] = reveal.value }
                .drawWithCache {
                    val pad = 8.dp.toPx()
                    val top = axisInset.toPx()
                    val baseline = size.height - top
                    val width = (size.width - 2 * pad).coerceAtLeast(0f)
                    fun x(day: Double) = if (daySpan == 0L) size.width / 2
                        else pad + ((day - firstDay) / daySpan * width).toFloat()
                    fun y(value: Double) = baseline - ((value - min) / (max - min)).toFloat() * (baseline - top)
                    val positions = observations.map { Offset(x(it.day.toDouble()), y(it.value)) }
                    val first = positions.first()
                    val last = positions.last()
                    val gridY = levels.map(::y)
                    val stroke = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    val barWidth = (width / (daySpan + 1) * .68f).coerceIn(1f, 12.dp.toPx())
                    val outline = Path().apply {
                        moveTo(first.x, first.y)
                        curve.forEach { segment ->
                            val third = (segment.to.day - segment.from.day) / 3.0
                            cubicTo(x(segment.from.day + third), y(segment.firstControlValue),
                                x(segment.to.day - third), y(segment.secondControlValue),
                                x(segment.to.day.toDouble()), y(segment.to.value))
                        }
                    }
                    val underCurve = Path().apply {
                        addPath(outline)
                        lineTo(last.x, baseline)
                        lineTo(first.x, baseline)
                        close()
                    }
                    val fill = Brush.verticalGradient(listOf(plot.copy(alpha = .28f), Color.Transparent), top, baseline)
                    val dashed = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 3.dp.toPx()))
                    onDrawBehind {
                        gridY.forEach { level -> drawLine(grid, Offset(pad, level), Offset(size.width - pad, level), .75.dp.toPx()) }
                        if (bars) {
                            positions.forEach { point -> drawLine(plot, Offset(point.x, baseline), point, barWidth) }
                        } else {
                            val fraction = reveal.value
                            val right = first.x + (last.x - first.x) * fraction
                            if (curve.isNotEmpty()) clipRect(right = right + if (fraction == 1f) 2.dp.toPx() else 0f) {
                                drawPath(underCurve, fill)
                                drawPath(outline, plot, style = stroke)
                            }
                            positions.forEach { point ->
                                if (point.x <= right) drawCircle(plot, 2.5.dp.toPx(), point,
                                    alpha = if (positions.size == 1) fraction else 1f)
                            }
                            if (fraction == 1f) {
                                drawLine(grid, Offset(last.x, last.y), Offset(last.x, baseline), .75.dp.toPx(), pathEffect = dashed)
                                drawCircle(halo, 6.dp.toPx(), last)
                                drawCircle(plot, 3.6.dp.toPx(), last)
                                drawCircle(card, 1.4.dp.toPx(), last)
                            }
                        }
                    }
                })
            val formatter = DateTimeFormatter.ofPattern(if (start.year != end.year) "dd.MM.yy" else "dd.MM")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = if (daySpan == 0L) Arrangement.Center else Arrangement.SpaceBetween) {
                Text(start.format(formatter), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                if (daySpan > 0) Text(end.format(formatter), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
        }
    }
}

@Composable private fun WeightDialog(existing: WeightEntry?, dismiss: () -> Unit, save: (WeightEntry) -> Unit) {
    var weight by remember { mutableStateOf(existing?.kilograms?.toString() ?: "") }
    var date by remember { mutableStateOf(existing?.date ?: LocalDate.now()) }
    var calendar by remember { mutableStateOf(false) }
    val number = weight.replace(',', '.').toDoubleOrNull()
    val valid = number != null && number.isFinite() && number in 1.0..500.0
    val dateValid = !date.isAfter(LocalDate.now())
    WellnessDialog(onDismissRequest = dismiss, title = { Text(stringResource(if (existing == null) R.string.add_weight else R.string.edit_weight)) },
        text = { Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            WellnessTextButton(onClick = { calendar = true }) { Text(dateLabel(date)) }
            if (!dateValid) Text(stringResource(R.string.weight_date_error), color = MaterialTheme.colorScheme.error)
            WellnessTextField(weight, { weight = it }, label = { Text(stringResource(R.string.weight_kg)) },
                singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), isError = weight.isNotBlank() && !valid,
                supportingText = if (weight.isNotBlank() && !valid) ({ Text(stringResource(R.string.weight_error)) }) else null, colors = wellnessFieldColors())
        } }, confirmButton = { WellnessTextButton(onClick = { save(WeightEntry(existing?.id ?: java.util.UUID.randomUUID().toString(), date, number!!)) }, enabled = valid && dateValid) { Text(stringResource(R.string.save)) } },
        dismissButton = { WellnessTextButton(onClick = dismiss) { Text(stringResource(R.string.cancel)) } })
    if (calendar) CalendarDialog(date, { calendar = false }, { date = it })
}

package com.tamaqai.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.tamaqai.R
import com.tamaqai.domain.model.Meal
import com.tamaqai.domain.model.MealType
import com.tamaqai.ui.components.matteSurface
import com.tamaqai.ui.components.wellnessChipColors
import com.tamaqai.ui.theme.AccentBrown
import com.tamaqai.ui.theme.ControlOutline
import com.tamaqai.ui.theme.TextSecondary

internal sealed interface DiaryRow {
    val key: String
    data class Header(val type: MealType, val count: Int, val expanded: Boolean) : DiaryRow {
        override val key = "meal-section-${type.name}"
    }
    data class Entry(val meal: Meal) : DiaryRow { override val key = meal.uid }
    data class Empty(val type: MealType) : DiaryRow { override val key = "empty-section-${type.name}" }
}

internal val MealType.sectionBit get() = 1 shl ordinal

internal fun diaryRows(meals: List<Meal>, expandedMask: Int): List<DiaryRow> {
    val groups = meals.groupBy(Meal::mealType)
    return buildList {
        for (type in MealType.entries) {
            val entries = groups[type].orEmpty()
            if (type == MealType.Other && entries.isEmpty()) continue
            val expanded = (expandedMask and type.sectionBit) != 0
            add(DiaryRow.Header(type, entries.size, expanded))
            if (expanded) {
                if (entries.isEmpty()) add(DiaryRow.Empty(type))
                else entries.forEach { add(DiaryRow.Entry(it)) }
            }
        }
    }
}

@Composable
internal fun MealSectionHeader(header: DiaryRow.Header, onToggle: () -> Unit) {
    val description = stringResource(if (header.expanded) R.string.drawer_expanded else R.string.drawer_collapsed)
    val icon = when (header.type) {
        MealType.Breakfast -> Icons.Outlined.FreeBreakfast
        MealType.Lunch -> Icons.Outlined.WbSunny
        MealType.Dinner -> Icons.Outlined.NightsStay
        MealType.Snack -> Icons.Outlined.BakeryDining
        MealType.Other -> Icons.Outlined.RestaurantMenu
    }
    Row(
        Modifier.fillMaxWidth().matteSurface().testTag(header.key)
            .clickable(role = Role.Button, onClick = onToggle)
            .semantics { heading(); stateDescription = description }
            .heightIn(min = 55.dp).padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, Modifier.size(21.dp), tint = AccentBrown)
        Text(header.type.label(), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        Text(pluralStringResource(R.plurals.meal_count, header.count, header.count),
            style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        Icon(if (header.expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
            null, Modifier.size(20.dp), tint = TextSecondary)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MealTypePicker(selected: MealType?, onSelect: (MealType) -> Unit, enabled: Boolean = true) {
    FlowRow(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MealType.entries.forEach { type ->
            FilterChip(
                selected = selected == type,
                onClick = { onSelect(type) },
                label = { Text(type.label()) },
                modifier = Modifier.testTag("meal-type-${type.name}"),
                enabled = enabled,
                colors = wellnessChipColors(),
                border = FilterChipDefaults.filterChipBorder(enabled, selected == type,
                    borderColor = ControlOutline, selectedBorderColor = AccentBrown),
            )
        }
    }
}

package com.tamaqai.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.tamaqai.ui.screens.HistoryCalendar
import com.tamaqai.ui.theme.TamaqTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class HistoryCalendarLayoutTest {
    @get:Rule val compose = createComposeRule()

    @Test fun edgeDateHighlightsStayInsideCardAndGuttersRemainTappable() {
        // March starts on Sunday, putting today's outline in the last column of a six-week grid.
        val month = YearMonth.of(2026, 3)
        val sunday = month.atDay(1)
        val monday = month.atDay(2)
        var picked: LocalDate? = null
        compose.setContent {
            val originalDensity = LocalDensity.current.density
            CompositionLocalProvider(LocalDensity provides Density(originalDensity, 1.3f)) {
                TamaqTheme(darkTheme = true) {
                    var selected by remember { mutableStateOf<LocalDate?>(null) }
                    // The production 360dp layout uses a 12dp parent gutter on each side.
                    Box(Modifier.requiredWidth(336.dp)) {
                        HistoryCalendar(month, sunday, selected, mapOf(sunday to 2, monday to 1),
                            onMonth = {}, onSelect = { picked = it; selected = it }, onOpen = {})
                    }
                }
            }
        }
        val card = compose.onNodeWithTag("history-calendar", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        for (date in listOf(sunday, monday)) {
            val cell = compose.onNodeWithTag("history-day-$date")
            val hit = cell.fetchSemanticsNode().boundsInRoot
            val mark = compose.onNodeWithTag("history-day-marker-$date", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            val density = compose.density.density
            // Pixel rounding can distribute one extra pixel to another column.
            assertTrue(hit.width >= 48f * density - 1f && hit.height >= 48f * density - 1f)
            assertTrue(mark.left - hit.left >= 4f * density - 1f && hit.right - mark.right >= 4f * density - 1f)
            assertTrue(mark.top > hit.top && mark.bottom < hit.bottom)
            assertTrue(mark.left > card.left && mark.right < card.right)
            cell.performTouchInput { click(Offset(if (date == sunday) width - 1f else 1f, center.y)) }
            cell.assertIsSelected()
            compose.runOnIdle { assertEquals(date, picked) }
        }
    }
}

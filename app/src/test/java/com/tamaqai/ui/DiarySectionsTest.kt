package com.tamaqai.ui

import com.tamaqai.domain.model.*
import com.tamaqai.ui.screens.DiaryRow
import com.tamaqai.ui.screens.diaryRows
import com.tamaqai.ui.screens.sectionBit
import org.junit.Assert.*
import org.junit.Test

class DiarySectionsTest {
    private fun meal(uid: String, type: MealType) = Meal(uid = uid, mealType = type, status = MealStatus.Confirmed,
        nutrition = Nutrition(uid, 100, 5, 3, 12), details = MealDetails(emptyList()))

    @Test fun collapsedDayIncludesFourNamedMealsAndOnlyAddsUncategorizedWhenNeeded() {
        val headers = diaryRows(emptyList(), 0).filterIsInstance<DiaryRow.Header>()
        assertEquals(listOf(MealType.Breakfast, MealType.Lunch, MealType.Dinner, MealType.Snack), headers.map { it.type })
        assertTrue(headers.all { it.count == 0 && !it.expanded })
        val legacy = meal("legacy", MealType.Other)
        val rows = diaryRows(listOf(legacy), MealType.Other.sectionBit)
        assertEquals(DiaryRow.Header(MealType.Other, 1, true), rows[4])
        assertEquals(DiaryRow.Entry(legacy), rows.last())
    }

    @Test fun expansionKeepsExistingOrderAndMovingADishChangesOnlyItsGroup() {
        val first = meal("first", MealType.Breakfast)
        val second = meal("second", MealType.Breakfast)
        val dinner = meal("dinner", MealType.Dinner)
        val mask = MealType.Breakfast.sectionBit or MealType.Snack.sectionBit
        val before = diaryRows(listOf(first, dinner, second), mask)
        assertEquals(listOf(first, second), before.filterIsInstance<DiaryRow.Entry>().map { it.meal })
        assertTrue(DiaryRow.Empty(MealType.Snack) in before)
        val after = diaryRows(listOf(first.copy(mealType = MealType.Dinner), dinner, second), mask)
        assertEquals(listOf(second), after.filterIsInstance<DiaryRow.Entry>().map { it.meal })
        assertTrue(DiaryRow.Header(MealType.Dinner, 2, false) in after)
        assertEquals(1, after.count { it.key == second.uid })
    }
}
